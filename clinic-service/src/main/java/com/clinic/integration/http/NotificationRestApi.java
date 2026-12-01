package com.clinic.integration.http;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.List;

/**
 * Декларативний HTTP-клієнт (Spring HTTP Interface): достатньо описати інтерфейс,
 * реалізацію Spring створює сам. Цей тип використовує лише HttpNotificationAdapter.
 */
@HttpExchange("/api/lookup")
public interface NotificationRestApi {

    @GetExchange("/appointments/{appointmentId}/notifications/latest")
    NotificationInfoDto latest(@PathVariable Long appointmentId);

    @GetExchange("/appointments/{appointmentId}/notifications")
    List<NotificationInfoDto> history(@PathVariable Long appointmentId);

    @GetExchange("/notifications/stats")
    NotificationStatsDto stats();
}
