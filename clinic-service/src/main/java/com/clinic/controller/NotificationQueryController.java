package com.clinic.controller;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.integration.port.NotificationLookup;
import com.clinic.integration.port.NotificationStatsLookup;
import com.clinic.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Три бізнес-дії, яким потрібні дані сервісу сповіщень:
 *  1) останнє сповіщення по запису на прийом;
 *  2) історія сповіщень по запису;
 *  3) зведена статистика (лише ADMIN).
 * Контролер знає лише порти: який саме адаптер (HTTP чи gRPC) працює, йому байдуже.
 * Спочатку перевіряється доступ до самого запису (appointmentService.findById).
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class NotificationQueryController {

    private final AppointmentService appointmentService;
    private final NotificationLookup notificationLookup;
    private final NotificationStatsLookup notificationStatsLookup;

    @GetMapping("/appointments/{id}/notifications/latest")
    public NotificationInfoDto latest(@PathVariable Long id) {
        appointmentService.findById(id);
        return notificationLookup.latestFor(id);
    }

    @GetMapping("/appointments/{id}/notifications")
    public List<NotificationInfoDto> history(@PathVariable Long id) {
        appointmentService.findById(id);
        return notificationLookup.historyFor(id);
    }

    @GetMapping("/notifications/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public NotificationStatsDto stats() {
        return notificationStatsLookup.currentStats();
    }
}
