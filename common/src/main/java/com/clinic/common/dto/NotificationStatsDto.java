package com.clinic.common.dto;

/**
 * Зведена статистика сповіщень: усього, надіслано, пропущено (немає email).
 */
public record NotificationStatsDto(long total, long sent, long skipped) {
}
