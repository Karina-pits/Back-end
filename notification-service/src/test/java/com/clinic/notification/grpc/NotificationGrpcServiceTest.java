package com.clinic.notification.grpc;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.contracts.notification.AppointmentRequest;
import com.clinic.contracts.notification.NotificationListReply;
import com.clinic.contracts.notification.NotificationReply;
import com.clinic.contracts.notification.StatsReply;
import com.clinic.contracts.notification.StatsRequest;
import com.clinic.notification.service.NotificationQueryService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * gRPC-сервіс перевіряється напряму: StreamObserver замоканий, сервер не піднімається.
 */
@ExtendWith(MockitoExtension.class)
class NotificationGrpcServiceTest {

    @Mock
    private NotificationQueryService queryService;

    @InjectMocks
    private NotificationGrpcService service;

    private final AppointmentRequest request = AppointmentRequest.newBuilder().setAppointmentId(5L).build();

    private NotificationInfoDto info() {
        return new NotificationInfoDto(1L, "CREATED", 5L, "Тема", "SENT", LocalDateTime.of(2026, 11, 19, 10, 15, 30));
    }

    @Test
    @SuppressWarnings("unchecked")
    void getLatestNotification_found_returnsReply() {
        when(queryService.findLatest(5L)).thenReturn(Optional.of(info()));
        StreamObserver<NotificationReply> observer = mock(StreamObserver.class);

        service.getLatestNotification(request, observer);

        ArgumentCaptor<NotificationReply> reply = ArgumentCaptor.forClass(NotificationReply.class);
        verify(observer).onNext(reply.capture());
        verify(observer).onCompleted();
        assertThat(reply.getValue().getAppointmentId()).isEqualTo(5L);
        assertThat(reply.getValue().getStatus()).isEqualTo("SENT");
        assertThat(reply.getValue().getProcessedAt()).isEqualTo("2026-11-19T10:15:30");
    }

    @Test
    @SuppressWarnings("unchecked")
    void getLatestNotification_missing_returnsGrpcNotFoundStatus() {
        when(queryService.findLatest(5L)).thenReturn(Optional.empty());
        StreamObserver<NotificationReply> observer = mock(StreamObserver.class);

        service.getLatestNotification(request, observer);

        ArgumentCaptor<Throwable> error = ArgumentCaptor.forClass(Throwable.class);
        verify(observer).onError(error.capture());
        assertThat(Status.fromThrowable(error.getValue()).getCode()).isEqualTo(Status.Code.NOT_FOUND);
        verify(observer, never()).onNext(any());
    }

    @Test
    @SuppressWarnings("unchecked")
    void listNotifications_returnsAllItems() {
        when(queryService.findAll(5L)).thenReturn(List.of(info(), info()));
        StreamObserver<NotificationListReply> observer = mock(StreamObserver.class);

        service.listNotifications(request, observer);

        ArgumentCaptor<NotificationListReply> reply = ArgumentCaptor.forClass(NotificationListReply.class);
        verify(observer).onNext(reply.capture());
        assertThat(reply.getValue().getNotificationsCount()).isEqualTo(2);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getNotificationStats_returnsCounters() {
        when(queryService.stats()).thenReturn(new NotificationStatsDto(3, 2, 1));
        StreamObserver<StatsReply> observer = mock(StreamObserver.class);

        service.getNotificationStats(StatsRequest.getDefaultInstance(), observer);

        ArgumentCaptor<StatsReply> reply = ArgumentCaptor.forClass(StatsReply.class);
        verify(observer).onNext(reply.capture());
        assertThat(reply.getValue().getTotal()).isEqualTo(3);
        assertThat(reply.getValue().getSent()).isEqualTo(2);
        assertThat(reply.getValue().getSkipped()).isEqualTo(1);
    }
}
