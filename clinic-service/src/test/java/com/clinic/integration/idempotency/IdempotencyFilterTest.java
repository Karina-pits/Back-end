package com.clinic.integration.idempotency;

import com.clinic.security.SecurityUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.lenient;

/**
 * Фільтр перевіряється без Spring і без БД: сховище замінене простою реалізацією в пам'яті.
 */
@ExtendWith(MockitoExtension.class)
class IdempotencyFilterTest {

    static class InMemoryStore implements IdempotencyStore {
        private final Set<String> claimed = ConcurrentHashMap.newKeySet();
        private final Map<String, StoredResponse> completed = new ConcurrentHashMap<>();

        private static String id(String userId, String key) {
            return userId + "|" + key;
        }

        @Override
        public Claim tryClaim(String userId, String key) {
            return claimed.add(id(userId, key)) ? Claim.CLAIMED : Claim.DUPLICATE;
        }

        @Override
        public Optional<StoredResponse> findCompleted(String userId, String key) {
            return Optional.ofNullable(completed.get(id(userId, key)));
        }

        @Override
        public void complete(String userId, String key, StoredResponse response) {
            completed.put(id(userId, key), response);
        }

        @Override
        public void release(String userId, String key) {
            claimed.remove(id(userId, key));
            completed.remove(id(userId, key));
        }
    }

    @Mock
    private SecurityUtils securityUtils;

    private InMemoryStore store;
    private IdempotencyFilter filter;
    private final AtomicInteger controllerCalls = new AtomicInteger();
    private volatile int nextStatus;

    /** "Контролер": рахує виклики, повертає статус nextStatus і тіло з номером виклику. */
    private final FilterChain controller = (request, response) -> {
        int n = controllerCalls.incrementAndGet();
        HttpServletResponse http = (HttpServletResponse) response;
        http.setStatus(nextStatus);
        http.setContentType("application/json");
        http.getWriter().write("{\"id\":" + n + "}");
    };

    @BeforeEach
    void setUp() {
        store = new InMemoryStore();
        filter = new IdempotencyFilter(store, securityUtils);
        nextStatus = 201;
    }

    private MockHttpServletResponse post(String user, String key, FilterChain chain) throws Exception {
        lenient().when(securityUtils.getCurrentUserId()).thenReturn(user);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/appointments");
        if (key != null) {
            request.addHeader("Idempotency-Key", key);
        }
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, chain);
        return response;
    }

    @Test
    void firstRequest_isProcessedAndResponseIsReturned() throws Exception {
        MockHttpServletResponse response = post("user-1", "k-1", controller);

        assertThat(response.getStatus()).isEqualTo(201);
        assertThat(response.getContentAsString()).isEqualTo("{\"id\":1}");
        assertThat(controllerCalls).hasValue(1);
    }

    @Test
    void sameKeySameUser_secondRequestGetsStoredResponseWithoutCreatingAgain() throws Exception {
        post("user-1", "k-1", controller);

        MockHttpServletResponse second = post("user-1", "k-1", controller);

        assertThat(controllerCalls).hasValue(1); // контролер викликано лише раз
        assertThat(second.getStatus()).isEqualTo(201);
        assertThat(second.getContentAsString()).isEqualTo("{\"id\":1}"); // та сама відповідь
        assertThat(second.getHeader("Idempotency-Replayed")).isEqualTo("true");
    }

    @Test
    void sameKeyDifferentUsers_areTwoSeparateRequests() throws Exception {
        post("user-1", "k-1", controller);

        MockHttpServletResponse other = post("user-2", "k-1", controller);

        assertThat(controllerCalls).hasValue(2);
        assertThat(other.getContentAsString()).isEqualTo("{\"id\":2}");
    }

    @Test
    void serverError5xx_isNotStoredSoClientCanRetry() throws Exception {
        nextStatus = 500;
        MockHttpServletResponse failed = post("user-1", "k-1", controller);

        nextStatus = 201;
        MockHttpServletResponse retry = post("user-1", "k-1", controller);

        assertThat(failed.getStatus()).isEqualTo(500);
        assertThat(retry.getStatus()).isEqualTo(201);
        assertThat(controllerCalls).hasValue(2); // повтор справді виконано
    }

    @Test
    void clientError4xx_isStoredAndReplayed() throws Exception {
        nextStatus = 400;
        post("user-1", "k-1", controller);

        MockHttpServletResponse second = post("user-1", "k-1", controller);

        assertThat(second.getStatus()).isEqualTo(400);
        assertThat(controllerCalls).hasValue(1);
    }

    @Test
    void requestWithoutKey_worksAsUsual() throws Exception {
        post("user-1", null, controller);
        post("user-1", null, controller);

        assertThat(controllerCalls).hasValue(2);
    }

    @Test
    void otherEndpointOrMethod_isNotAffected() throws Exception {
        lenient().when(securityUtils.getCurrentUserId()).thenReturn("user-1");
        for (int i = 0; i < 2; i++) {
            MockHttpServletRequest get = new MockHttpServletRequest("GET", "/api/appointments");
            get.addHeader("Idempotency-Key", "k-1");
            filter.doFilter(get, new MockHttpServletResponse(), controller);
        }

        assertThat(controllerCalls).hasValue(2);
    }

    @Test
    void firstRequestStillInProgress_returns409AndDoesNotCreateAgain() throws Exception {
        store.tryClaim("user-1", "k-1"); // перший запит "ще виконується"

        MockHttpServletResponse response = post("user-1", "k-1", controller);

        assertThat(response.getStatus()).isEqualTo(409);
        assertThat(controllerCalls).hasValue(0);
    }

    @Test
    void controllerThrows_keyIsReleasedSoRetryIsProcessed() throws Exception {
        FilterChain failing = (request, response) -> {
            throw new ServletException("boom");
        };
        assertThrows(ServletException.class, () -> post("user-1", "k-1", failing));

        MockHttpServletResponse retry = post("user-1", "k-1", controller);

        assertThat(retry.getStatus()).isEqualTo(201);
        assertThat(controllerCalls).hasValue(1);
    }
}
