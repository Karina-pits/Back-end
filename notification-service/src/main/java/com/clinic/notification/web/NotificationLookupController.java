package com.clinic.notification.web;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.notification.service.NotificationQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Перший спосіб отримати дані: REST. Другий спосіб (gRPC) дивись NotificationGrpcService.
 */
@RestController
@RequestMapping("/api/lookup")
@RequiredArgsConstructor
public class NotificationLookupController {

    private final NotificationQueryService queryService;

    @GetMapping("/appointments/{appointmentId}/notifications/latest")
    public ResponseEntity<NotificationInfoDto> latest(@PathVariable Long appointmentId) {
        return queryService.findLatest(appointmentId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/appointments/{appointmentId}/notifications")
    public List<NotificationInfoDto> history(@PathVariable Long appointmentId) {
        return queryService.findAll(appointmentId);
    }

    @GetMapping("/notifications/stats")
    public NotificationStatsDto stats() {
        return queryService.stats();
    }
}
