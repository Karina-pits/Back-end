package com.clinic.notification.service;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.notification.entity.AppointmentNotification;
import com.clinic.notification.repository.AppointmentNotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationQueryServiceTest {

    @Mock
    private AppointmentNotificationRepository repository;

    @InjectMocks
    private NotificationQueryService service;

    private AppointmentNotification notification(String status) {
        return new AppointmentNotification("e-1", "CREATED", 5L, "patient@clinic.local", "Тема", "Текст",
                status, LocalDateTime.of(2026, 11, 19, 10, 15, 30));
    }

    @Test
    void findLatest_existing_mapsEntityToDtoWithoutEmail() {
        when(repository.findFirstByAppointmentIdOrderByIdDesc(5L)).thenReturn(Optional.of(notification("SENT")));

        Optional<NotificationInfoDto> result = service.findLatest(5L);

        assertThat(result).isPresent();
        assertThat(result.get().appointmentId()).isEqualTo(5L);
        assertThat(result.get().eventType()).isEqualTo("CREATED");
        assertThat(result.get().status()).isEqualTo("SENT");
    }

    @Test
    void findLatest_noNotifications_returnsEmpty() {
        when(repository.findFirstByAppointmentIdOrderByIdDesc(5L)).thenReturn(Optional.empty());

        assertThat(service.findLatest(5L)).isEmpty();
    }

    @Test
    void findAll_mapsEveryRecord() {
        when(repository.findByAppointmentIdOrderByIdAsc(5L))
                .thenReturn(List.of(notification("SENT"), notification("SKIPPED_NO_EMAIL")));

        assertThat(service.findAll(5L)).hasSize(2);
    }

    @Test
    void stats_countsTotalSentAndSkipped() {
        when(repository.count()).thenReturn(5L);
        when(repository.countByStatus(NotificationProcessingService.STATUS_SENT)).thenReturn(3L);
        when(repository.countByStatus(NotificationProcessingService.STATUS_SKIPPED)).thenReturn(2L);

        assertThat(service.stats()).isEqualTo(new NotificationStatsDto(5, 3, 2));
    }
}
