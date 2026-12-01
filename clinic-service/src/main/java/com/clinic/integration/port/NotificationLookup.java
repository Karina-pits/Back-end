package com.clinic.integration.port;

import com.clinic.common.dto.NotificationInfoDto;

import java.util.List;

/**
 * ПОРТ: що clinic-service потребує від сервісу сповіщень. Контролери й сервіси знають
 * лише цей інтерфейс і нічого не знають про HTTP чи gRPC.
 *
 * @throws com.clinic.integration.exception.NotificationNotFoundException       якщо даних немає
 * @throws com.clinic.integration.exception.NotificationUnavailableException    якщо сервіс недоступний
 */
public interface NotificationLookup {

    /** Останнє сповіщення. Якщо сповіщень немає, кидає NotificationNotFoundException. */
    NotificationInfoDto latestFor(Long appointmentId);

    /** Уся історія сповіщень (порожній список, якщо їх немає). */
    List<NotificationInfoDto> historyFor(Long appointmentId);
}
