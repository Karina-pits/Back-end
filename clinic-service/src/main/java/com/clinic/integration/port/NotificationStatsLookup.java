package com.clinic.integration.port;

import com.clinic.common.dto.NotificationStatsDto;

/**
 * ПОРТ: зведена статистика сповіщень.
 *
 * @throws com.clinic.integration.exception.NotificationUnavailableException якщо сервіс недоступний
 */
public interface NotificationStatsLookup {

    NotificationStatsDto currentStats();
}
