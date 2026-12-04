package com.clinic.notification.web;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.notification.service.NotificationQueryService;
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
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class NotificationLookupControllerTest {

    @Mock
    private NotificationQueryService queryService;

    @InjectMocks
    private NotificationLookupController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private NotificationInfoDto info() {
        return new NotificationInfoDto(1L, "CREATED", 5L, "Тема", "SENT", LocalDateTime.of(2026, 11, 19, 10, 15, 30));
    }

    @Test
    void latest_found_returns200() throws Exception {
        when(queryService.findLatest(5L)).thenReturn(Optional.of(info()));

        mockMvc.perform(get("/api/lookup/appointments/5/notifications/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SENT"));
    }

    @Test
    void latest_missing_returns404() throws Exception {
        when(queryService.findLatest(5L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/lookup/appointments/5/notifications/latest"))
                .andExpect(status().isNotFound());
    }

    @Test
    void history_returnsList() throws Exception {
        when(queryService.findAll(5L)).thenReturn(List.of(info(), info()));

        mockMvc.perform(get("/api/lookup/appointments/5/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void stats_returns200() throws Exception {
        when(queryService.stats()).thenReturn(new NotificationStatsDto(3, 2, 1));

        mockMvc.perform(get("/api/lookup/notifications/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sent").value(2));
    }
}
