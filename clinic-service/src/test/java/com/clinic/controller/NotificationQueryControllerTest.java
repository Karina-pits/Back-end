package com.clinic.controller;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.integration.exception.IntegrationExceptionHandler;
import com.clinic.integration.exception.NotificationNotFoundException;
import com.clinic.integration.exception.NotificationUnavailableException;
import com.clinic.integration.port.NotificationLookup;
import com.clinic.integration.port.NotificationStatsLookup;
import com.clinic.service.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Контролер працює лише з портами (замоканi), а обробник винятків перетворює
 * власні винятки на 404 і 503.
 */
@ExtendWith(MockitoExtension.class)
class NotificationQueryControllerTest {

    @Mock
    private AppointmentService appointmentService;
    @Mock
    private NotificationLookup notificationLookup;
    @Mock
    private NotificationStatsLookup notificationStatsLookup;

    @InjectMocks
    private NotificationQueryController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new IntegrationExceptionHandler())
                .build();
    }

    private NotificationInfoDto info() {
        return new NotificationInfoDto(1L, "CREATED", 5L, "Тема", "SENT", LocalDateTime.of(2026, 11, 19, 10, 15, 30));
    }

    @Test
    void latest_found_returns200AndChecksAccessToAppointmentFirst() throws Exception {
        when(notificationLookup.latestFor(5L)).thenReturn(info());

        mockMvc.perform(get("/api/appointments/5/notifications/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SENT"));

        verify(appointmentService).findById(5L);
    }

    @Test
    void latest_notFound_returns404() throws Exception {
        when(notificationLookup.latestFor(5L)).thenThrow(new NotificationNotFoundException("немає"));

        mockMvc.perform(get("/api/appointments/5/notifications/latest"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void latest_serviceUnavailable_returns503WithRetryAfter() throws Exception {
        when(notificationLookup.latestFor(5L))
                .thenThrow(new NotificationUnavailableException("недоступно", new RuntimeException("boom")));

        mockMvc.perform(get("/api/appointments/5/notifications/latest"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().string("Retry-After", "5"))
                .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void history_returnsListFromPort() throws Exception {
        when(notificationLookup.historyFor(5L)).thenReturn(List.of(info(), info()));

        mockMvc.perform(get("/api/appointments/5/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void stats_returnsStatsFromPort() throws Exception {
        when(notificationStatsLookup.currentStats()).thenReturn(new NotificationStatsDto(3, 2, 1));

        mockMvc.perform(get("/api/notifications/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3));
    }
}
