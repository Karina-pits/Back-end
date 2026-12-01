package com.clinic.common.dto;

import java.time.LocalDateTime;

/**
 * Дані про сповіщення. notification-service віддає їх у REST-відповідях,
 * clinic-service отримує їх із обох адаптерів (HTTP і gRPC). Email навмисно не передається.
 */
public record NotificationInfoDto(
        Long id,
        String eventType,
        Long appointmentId,
        String subject,
        String status,
        LocalDateTime processedAt) {
}
