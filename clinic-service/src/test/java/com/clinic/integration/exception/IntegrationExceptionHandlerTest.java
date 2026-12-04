package com.clinic.integration.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Обробник перетворює власні винятки інтеграції на 404 і 503; для "вимикач розімкнений"
 * повідомлення інше, ніж для звичайної недоступності сервісу.
 */
class IntegrationExceptionHandlerTest {

    @RestController
    static class StubController {
        static volatile RuntimeException toThrow;

        @GetMapping("/stub")
        String get() {
            throw toThrow;
        }
    }

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new StubController())
                .setControllerAdvice(new IntegrationExceptionHandler())
                .build();
    }

    @Test
    void notFound_returns404() throws Exception {
        StubController.toThrow = new NotificationNotFoundException("немає");

        mockMvc.perform(get("/stub"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void unavailable_returns503() throws Exception {
        StubController.toThrow = new NotificationUnavailableException("недоступно", new RuntimeException("boom"));

        mockMvc.perform(get("/stub"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.message").value(not(containsString("вимикач"))));
    }

    @Test
    void circuitOpen_returns503WithExplanationAboutCircuitBreaker() throws Exception {
        StubController.toThrow = new NotificationCircuitOpenException(
                "Спрацював захисний вимикач (circuit breaker). Спробуйте через кілька секунд",
                new RuntimeException("rejected"));

        mockMvc.perform(get("/stub"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.message").value(containsString("вимикач")));
    }
}
