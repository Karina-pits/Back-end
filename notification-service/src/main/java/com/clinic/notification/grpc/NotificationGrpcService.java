package com.clinic.notification.grpc;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.contracts.notification.AppointmentRequest;
import com.clinic.contracts.notification.NotificationListReply;
import com.clinic.contracts.notification.NotificationQueryGrpc;
import com.clinic.contracts.notification.NotificationReply;
import com.clinic.contracts.notification.StatsReply;
import com.clinic.contracts.notification.StatsRequest;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.notification.service.NotificationQueryService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Другий спосіб отримати ті самі дані: gRPC. Бін існує лише коли notification.grpc.enabled=true.
 */
@Component
@ConditionalOnProperty(prefix = "notification.grpc", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
public class NotificationGrpcService extends NotificationQueryGrpc.NotificationQueryImplBase {

    private final NotificationQueryService queryService;

    @Override
    public void getLatestNotification(AppointmentRequest request, StreamObserver<NotificationReply> observer) {
        Optional<NotificationInfoDto> found = queryService.findLatest(request.getAppointmentId());
        if (found.isEmpty()) {
            observer.onError(Status.NOT_FOUND
                    .withDescription("No notifications for appointment " + request.getAppointmentId())
                    .asRuntimeException());
            return;
        }
        observer.onNext(toReply(found.get()));
        observer.onCompleted();
    }

    @Override
    public void listNotifications(AppointmentRequest request, StreamObserver<NotificationListReply> observer) {
        NotificationListReply.Builder reply = NotificationListReply.newBuilder();
        queryService.findAll(request.getAppointmentId()).forEach(n -> reply.addNotifications(toReply(n)));
        observer.onNext(reply.build());
        observer.onCompleted();
    }

    @Override
    public void getNotificationStats(StatsRequest request, StreamObserver<StatsReply> observer) {
        NotificationStatsDto stats = queryService.stats();
        observer.onNext(StatsReply.newBuilder()
                .setTotal(stats.total()).setSent(stats.sent()).setSkipped(stats.skipped()).build());
        observer.onCompleted();
    }

    private static NotificationReply toReply(NotificationInfoDto n) {
        return NotificationReply.newBuilder()
                .setId(n.id() == null ? 0 : n.id())
                .setEventType(n.eventType())
                .setAppointmentId(n.appointmentId())
                .setSubject(n.subject())
                .setStatus(n.status())
                .setProcessedAt(n.processedAt() == null ? "" : n.processedAt().toString())
                .build();
    }
}
