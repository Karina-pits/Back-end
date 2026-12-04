package com.clinic.integration.grpc;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.contracts.notification.AppointmentRequest;
import com.clinic.contracts.notification.NotificationQueryGrpc;
import com.clinic.contracts.notification.NotificationReply;
import com.clinic.contracts.notification.StatsReply;
import com.clinic.contracts.notification.StatsRequest;
import com.clinic.integration.exception.NotificationNotFoundException;
import com.clinic.integration.exception.NotificationUnavailableException;
import com.clinic.integration.port.NotificationGateway;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.springframework.beans.factory.DisposableBean;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Адаптер №2 до тих самих портів: працює через gRPC.
 *  - параметри каналу (адреса) приходять з конфігурації;
 *  - для КОЖНОГО виклику виставляється deadline;
 *  - NOT_FOUND -> NotificationNotFoundException, будь-який інший статус
 *    (UNAVAILABLE, DEADLINE_EXCEEDED, INTERNAL...) -> NotificationUnavailableException.
 */
public class GrpcNotificationAdapter implements NotificationGateway, DisposableBean {

    private final ManagedChannel channel;
    private final NotificationQueryGrpc.NotificationQueryBlockingStub stub;
    private final Duration deadline;

    public GrpcNotificationAdapter(String target, Duration deadline) {
        this.channel = ManagedChannelBuilder.forTarget(target).usePlaintext().build();
        this.stub = NotificationQueryGrpc.newBlockingStub(channel);
        this.deadline = deadline;
    }

    @Override
    public NotificationInfoDto latestFor(Long appointmentId) {
        return call(() -> toDto(withDeadline().getLatestNotification(request(appointmentId))),
                "сповіщення для запису " + appointmentId);
    }

    @Override
    public List<NotificationInfoDto> historyFor(Long appointmentId) {
        return call(() -> withDeadline().listNotifications(request(appointmentId))
                        .getNotificationsList().stream().map(GrpcNotificationAdapter::toDto).toList(),
                "історію сповіщень запису " + appointmentId);
    }

    @Override
    public NotificationStatsDto currentStats() {
        return call(() -> {
            StatsReply reply = withDeadline().getNotificationStats(StatsRequest.getDefaultInstance());
            return new NotificationStatsDto(reply.getTotal(), reply.getSent(), reply.getSkipped());
        }, "статистику сповіщень");
    }

    /** Deadline відлічується від моменту створення виклику, тому stub створюється заново для кожного виклику. */
    private NotificationQueryGrpc.NotificationQueryBlockingStub withDeadline() {
        return stub.withDeadlineAfter(deadline.toMillis(), TimeUnit.MILLISECONDS);
    }

    private static AppointmentRequest request(Long appointmentId) {
        return AppointmentRequest.newBuilder().setAppointmentId(appointmentId).build();
    }

    private static NotificationInfoDto toDto(NotificationReply reply) {
        LocalDateTime processedAt = reply.getProcessedAt().isBlank() ? null : LocalDateTime.parse(reply.getProcessedAt());
        return new NotificationInfoDto(reply.getId(), reply.getEventType(), reply.getAppointmentId(),
                reply.getSubject(), reply.getStatus(), processedAt);
    }

    private <T> T call(Supplier<T> action, String what) {
        try {
            return action.get();
        } catch (StatusRuntimeException e) {
            if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                throw new NotificationNotFoundException("Не знайдено: " + what);
            }
            throw new NotificationUnavailableException(
                    "Сервіс сповіщень недоступний (gRPC " + e.getStatus().getCode() + "): " + what, e);
        }
    }

    @Override
    public void destroy() throws InterruptedException {
        channel.shutdown();
        if (!channel.awaitTermination(2, TimeUnit.SECONDS)) {
            channel.shutdownNow();
        }
    }
}
