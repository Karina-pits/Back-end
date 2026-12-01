package com.clinic.integration.http;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.integration.config.NotificationClientConfig;
import com.clinic.integration.config.NotificationClientProperties;
import com.clinic.integration.exception.NotificationNotFoundException;
import com.clinic.integration.exception.NotificationUnavailableException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class HttpNotificationAdapterTest {

    private static final String BASE = "http://notification";
    private static final String NOTIFICATION_JSON = """
            {"id":1,"eventType":"CREATED","appointmentId":5,"subject":"Тема","status":"SENT","processedAt":"2026-11-19T10:15:30"}""";

    private MockRestServiceServer server;
    private HttpNotificationAdapter adapter;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
        server = MockRestServiceServer.bindTo(builder).build();
        adapter = new HttpNotificationAdapter(builder.build());
    }

    @Test
    void latestFor_found_mapsJsonToDto() {
        server.expect(requestTo(BASE + "/api/lookup/appointments/5/notifications/latest"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(NOTIFICATION_JSON, MediaType.APPLICATION_JSON));

        NotificationInfoDto dto = adapter.latestFor(5L);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.eventType()).isEqualTo("CREATED");
        assertThat(dto.status()).isEqualTo("SENT");
        assertThat(dto.processedAt()).isEqualTo(LocalDateTime.of(2026, 11, 19, 10, 15, 30));
        server.verify();
    }

    @Test
    void latestFor_http404_throwsNotFoundException() {
        server.expect(requestTo(BASE + "/api/lookup/appointments/5/notifications/latest"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThrows(NotificationNotFoundException.class, () -> adapter.latestFor(5L));
    }

    @Test
    void latestFor_http500_throwsUnavailableException() {
        server.expect(requestTo(BASE + "/api/lookup/appointments/5/notifications/latest"))
                .andRespond(withServerError());

        assertThrows(NotificationUnavailableException.class, () -> adapter.latestFor(5L));
    }

    @Test
    void latestFor_otherClientError_isAlsoUnavailable() {
        server.expect(requestTo(BASE + "/api/lookup/appointments/5/notifications/latest"))
                .andRespond(withBadRequest());

        assertThrows(NotificationUnavailableException.class, () -> adapter.latestFor(5L));
    }

    @Test
    void latestFor_connectionError_throwsUnavailableException() {
        server.expect(requestTo(BASE + "/api/lookup/appointments/5/notifications/latest"))
                .andRespond(request -> {
                    throw new IOException("connection refused");
                });

        assertThrows(NotificationUnavailableException.class, () -> adapter.latestFor(5L));
    }

    @Test
    void historyFor_parsesList() {
        server.expect(requestTo(BASE + "/api/lookup/appointments/5/notifications"))
                .andRespond(withSuccess("[" + NOTIFICATION_JSON + "," + NOTIFICATION_JSON + "]",
                        MediaType.APPLICATION_JSON));

        List<NotificationInfoDto> history = adapter.historyFor(5L);

        assertThat(history).hasSize(2);
    }

    @Test
    void currentStats_parsesJson() {
        server.expect(requestTo(BASE + "/api/lookup/notifications/stats"))
                .andRespond(withSuccess("{\"total\":3,\"sent\":2,\"skipped\":1}", MediaType.APPLICATION_JSON));

        NotificationStatsDto stats = adapter.currentStats();

        assertThat(stats).isEqualTo(new NotificationStatsDto(3, 2, 1));
    }

    // ---------------- справжні тайм-аути (без mock-сервера) ----------------

    @Test
    void readTimeout_slowServer_throwsUnavailableQuicklyInsteadOfHanging() throws Exception {
        HttpServer slowServer = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        slowServer.createContext("/", exchange -> {
            try {
                Thread.sleep(2_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            exchange.close();
        });
        slowServer.start();
        try {
            NotificationClientProperties.Rest rest = new NotificationClientProperties.Rest(
                    "http://localhost:" + slowServer.getAddress().getPort(),
                    Duration.ofMillis(300), Duration.ofMillis(300));
            HttpNotificationAdapter slowAdapter = new HttpNotificationAdapter(
                    NotificationClientConfig.createRestClient(rest));

            long start = System.nanoTime();
            assertThrows(NotificationUnavailableException.class, () -> slowAdapter.latestFor(5L));
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;

            assertThat(elapsedMs).isLessThan(1_500);
        } finally {
            slowServer.stop(0);
        }
    }

    @Test
    void connectionRefused_noServerOnPort_throwsUnavailable() throws IOException {
        int closedPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            closedPort = socket.getLocalPort();
        }
        NotificationClientProperties.Rest rest = new NotificationClientProperties.Rest(
                "http://localhost:" + closedPort, Duration.ofMillis(300), Duration.ofMillis(300));
        HttpNotificationAdapter deadAdapter = new HttpNotificationAdapter(NotificationClientConfig.createRestClient(rest));

        assertThrows(NotificationUnavailableException.class, () -> deadAdapter.latestFor(5L));
    }
}
