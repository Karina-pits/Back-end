package com.clinic.integration.grpc;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.contracts.notification.AppointmentRequest;
import com.clinic.contracts.notification.NotificationListReply;
import com.clinic.contracts.notification.NotificationQueryGrpc;
import com.clinic.contracts.notification.NotificationReply;
import com.clinic.contracts.notification.StatsReply;
import com.clinic.contracts.notification.StatsRequest;
import com.clinic.integration.exception.NotificationNotFoundException;
import com.clinic.integration.exception.NotificationUnavailableException;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Справжній gRPC-сервер на вільному порту з керованою поведінкою (без Spring-контексту).
 */
class GrpcNotificationAdapterTest {

    static class FakeService extends NotificationQueryGrpc.NotificationQueryImplBase {
        volatile long delayMs = 0;
        volatile Status failure = null;

        private void pause() {
            if (delayMs > 0) {
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        private static NotificationReply reply(long appointmentId) {
            return NotificationReply.newBuilder().setId(1).setEventType("CREATED")
                    .setAppointmentId(appointmentId).setSubject("Тема").setStatus("SENT")
                    .setProcessedAt("2026-11-19T10:15:30").build();
        }

        @Override
        public void getLatestNotification(AppointmentRequest request, StreamObserver<NotificationReply> observer) {
            pause();
            if (failure != null) {
                observer.onError(failure.asRuntimeException());
                return;
            }
            observer.onNext(reply(request.getAppointmentId()));
            observer.onCompleted();
        }

        @Override
        public void listNotifications(AppointmentRequest request, StreamObserver<NotificationListReply> observer) {
            pause();
            observer.onNext(NotificationListReply.newBuilder()
                    .addNotifications(reply(request.getAppointmentId()))
                    .addNotifications(reply(request.getAppointmentId())).build());
            observer.onCompleted();
        }

        @Override
        public void getNotificationStats(StatsRequest request, StreamObserver<StatsReply> observer) {
            observer.onNext(StatsReply.newBuilder().setTotal(3).setSent(2).setSkipped(1).build());
            observer.onCompleted();
        }
    }

    private FakeService fake;
    private Server server;
    private GrpcNotificationAdapter adapter;

    @BeforeEach
    void setUp() throws IOException {
        fake = new FakeService();
        server = ServerBuilder.forPort(0).addService(fake).build().start();
        adapter = new GrpcNotificationAdapter("localhost:" + server.getPort(), Duration.ofMillis(400));
    }

    @AfterEach
    void tearDown() throws InterruptedException {
        adapter.destroy();
        server.shutdownNow();
    }

    @Test
    void latestFor_found_mapsReplyToDto() {
        NotificationInfoDto dto = adapter.latestFor(5L);

        assertThat(dto.appointmentId()).isEqualTo(5L);
        assertThat(dto.eventType()).isEqualTo("CREATED");
        assertThat(dto.status()).isEqualTo("SENT");
        assertThat(dto.processedAt()).isEqualTo(LocalDateTime.of(2026, 11, 19, 10, 15, 30));
    }

    @Test
    void latestFor_serverReturnsNotFound_throwsNotFoundException() {
        fake.failure = Status.NOT_FOUND;

        assertThrows(NotificationNotFoundException.class, () -> adapter.latestFor(5L));
    }

    @Test
    void latestFor_serverReturnsOtherStatus_throwsUnavailableException() {
        fake.failure = Status.INTERNAL;

        assertThrows(NotificationUnavailableException.class, () -> adapter.latestFor(5L));
    }

    @Test
    void latestFor_slowServer_deadlineExceededBecomesUnavailable() {
        fake.delayMs = 1_500;

        long start = System.nanoTime();
        assertThrows(NotificationUnavailableException.class, () -> adapter.latestFor(5L));
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        assertThat(elapsedMs).isLessThan(1_200); // чекали приблизно deadline (400 мс), а не 1,5 с
    }

    @Test
    void historyFor_returnsAllMappedItems() {
        List<NotificationInfoDto> history = adapter.historyFor(5L);

        assertThat(history).hasSize(2);
    }

    @Test
    void currentStats_mapsReply() {
        assertThat(adapter.currentStats()).isEqualTo(new NotificationStatsDto(3, 2, 1));
    }

    @Test
    void latestFor_noServerListening_throwsUnavailableException() throws Exception {
        int closedPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            closedPort = socket.getLocalPort();
        }
        GrpcNotificationAdapter deadAdapter = new GrpcNotificationAdapter("localhost:" + closedPort,
                Duration.ofMillis(400));
        try {
            assertThrows(NotificationUnavailableException.class, () -> deadAdapter.latestFor(5L));
        } finally {
            deadAdapter.destroy();
        }
    }
}
