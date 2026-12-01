package com.clinic.notification.service;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.notification.entity.AppointmentNotification;
import com.clinic.notification.repository.AppointmentNotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Дані, якими володіє notification-service. Один і той самий код обслуговує
 * і REST-ендпоінти, і gRPC-методи (дві "обгортки" над однією логікою).
 */
@Service
@RequiredArgsConstructor
public class NotificationQueryService {

    private final AppointmentNotificationRepository repository;

    @Transactional(readOnly = true)
    public Optional<NotificationInfoDto> findLatest(Long appointmentId) {
        return repository.findFirstByAppointmentIdOrderByIdDesc(appointmentId).map(NotificationQueryService::toDto);
    }

    @Transactional(readOnly = true)
    public List<NotificationInfoDto> findAll(Long appointmentId) {
        return repository.findByAppointmentIdOrderByIdAsc(appointmentId).stream()
                .map(NotificationQueryService::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public NotificationStatsDto stats() {
        return new NotificationStatsDto(
                repository.count(),
                repository.countByStatus(NotificationProcessingService.STATUS_SENT),
                repository.countByStatus(NotificationProcessingService.STATUS_SKIPPED));
    }

    private static NotificationInfoDto toDto(AppointmentNotification n) {
        return new NotificationInfoDto(n.getId(), n.getEventType(), n.getAppointmentId(),
                n.getSubject(), n.getStatus(), n.getProcessedAt());
    }
}
