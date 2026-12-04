package com.clinic.integration.resilience;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.integration.exception.NotificationCircuitOpenException;
import com.clinic.integration.exception.NotificationNotFoundException;
import com.clinic.integration.exception.NotificationUnavailableException;
import com.clinic.integration.port.NotificationGateway;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.springboot3.circuitbreaker.autoconfigure.CircuitBreakerAutoConfiguration;
import io.github.resilience4j.springboot3.retry.autoconfigure.RetryAutoConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Мінімальний Spring-контекст зі справжнім Resilience4j (анотації працюють через AOP-проксі).
 * Справжній клієнт замінено керованим фейком. Параметри тут мінімальні, щоб тести були швидкими.
 */
@SpringJUnitConfig(ResilientNotificationGatewayTest.TestConfig.class)
@TestPropertySource(properties = {
        "resilience4j.retry.instances.notification.max-attempts=3",
        "resilience4j.retry.instances.notification.wait-duration=10ms",
        "resilience4j.retry.instances.notification.retry-exceptions=com.clinic.integration.exception.NotificationUnavailableException",
        "resilience4j.circuitbreaker.instances.notification.sliding-window-type=COUNT_BASED",
        "resilience4j.circuitbreaker.instances.notification.sliding-window-size=6",
        "resilience4j.circuitbreaker.instances.notification.minimum-number-of-calls=6",
        "resilience4j.circuitbreaker.instances.notification.failure-rate-threshold=50",
        "resilience4j.circuitbreaker.instances.notification.wait-duration-in-open-state=300ms",
        "resilience4j.circuitbreaker.instances.notification.permitted-number-of-calls-in-half-open-state=2",
        "resilience4j.circuitbreaker.instances.notification.automatic-transition-from-open-to-half-open-enabled=true",
        "resilience4j.circuitbreaker.instances.notification.record-exceptions=com.clinic.integration.exception.NotificationUnavailableException",
        "resilience4j.circuitbreaker.instances.notification.ignore-exceptions=com.clinic.integration.exception.NotificationNotFoundException"
})
class ResilientNotificationGatewayTest {

    /** Керований фейк "справжнього клієнта": за номером виклику вирішує, чи кинути виняток. */
    static class ControllableGateway implements NotificationGateway {
        final AtomicInteger calls = new AtomicInteger();
        volatile IntFunction<RuntimeException> behavior = n -> null;

        private void act() {
            RuntimeException failure = behavior.apply(calls.incrementAndGet());
            if (failure != null) {
                throw failure;
            }
        }

        @Override
        public NotificationInfoDto latestFor(Long appointmentId) {
            act();
            return new NotificationInfoDto(1L, "CREATED", appointmentId, "Тема", "SENT", null);
        }

        @Override
        public List<NotificationInfoDto> historyFor(Long appointmentId) {
            act();
            return List.of();
        }

        @Override
        public NotificationStatsDto currentStats() {
            act();
            return new NotificationStatsDto(1, 1, 0);
        }
    }

    @Configuration
    @ImportAutoConfiguration({AopAutoConfiguration.class, CircuitBreakerAutoConfiguration.class,
            RetryAutoConfiguration.class})
    @Import({ResilientNotificationGateway.class, ResilienceLoggingConfig.class})
    static class TestConfig {
        @Bean(name = "notificationGateway")
        ControllableGateway notificationGateway() {
            return new ControllableGateway();
        }
    }

    @Autowired
    private NotificationGateway gateway; // @Primary: декоратор
    @Autowired
    private ControllableGateway fake;
    @Autowired
    private CircuitBreakerRegistry registry;

    private Logger logger;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        fake.calls.set(0);
        fake.behavior = n -> null;
        registry.circuitBreaker("notification").reset();

        logger = (Logger) LoggerFactory.getLogger(ResilienceLoggingConfig.class);
        logger.setLevel(Level.INFO);
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(appender);
    }

    private static NotificationUnavailableException unavailable() {
        return new NotificationUnavailableException("service down", new RuntimeException("boom"));
    }

    private CircuitBreaker breaker() {
        return registry.circuitBreaker("notification");
    }

    /** Викликає шлюз, доки вимикач не розімкнеться (виклик відхилено). */
    private void openCircuit() {
        fake.behavior = n -> unavailable();
        NotificationCircuitOpenException rejected = null;
        for (int i = 0; i < 10 && rejected == null; i++) {
            try {
                gateway.latestFor(5L);
            } catch (NotificationUnavailableException ignored) {
                // тимчасова помилка: рахується як збій
            } catch (NotificationCircuitOpenException e) {
                rejected = e;
            }
        }
        assertThat(rejected).as("вимикач має розімкнутися").isNotNull();
    }

    // ---------------- Retry ----------------

    @Test
    void transientFailuresThenSuccess_areRetriedAndEachRetryIsLogged() {
        fake.behavior = n -> n < 3 ? unavailable() : null;

        NotificationInfoDto result = gateway.latestFor(5L);

        assertThat(result).isNotNull();
        assertThat(fake.calls).hasValue(3);
        long retryLogs = appender.list.stream()
                .filter(e -> e.getFormattedMessage().contains("[RETRY]")).count();
        assertThat(retryLogs).isGreaterThanOrEqualTo(2);
    }

    @Test
    void notFound_isNotRetried() {
        fake.behavior = n -> new NotificationNotFoundException("немає");

        assertThrows(NotificationNotFoundException.class, () -> gateway.latestFor(5L));

        assertThat(fake.calls).hasValue(1);
    }

    @Test
    void allAttemptsFail_throwsUnavailableAfterConfiguredNumberOfAttempts() {
        fake.behavior = n -> unavailable();

        assertThrows(NotificationUnavailableException.class, () -> gateway.latestFor(5L));

        assertThat(fake.calls).hasValue(3);
    }

    // ---------------- Circuit Breaker + fallback ----------------

    @Test
    void afterRepeatedFailures_circuitOpensAndRejectsWithoutReachingService() {
        openCircuit();
        int callsBefore = fake.calls.get();

        NotificationCircuitOpenException rejected =
                assertThrows(NotificationCircuitOpenException.class, () -> gateway.latestFor(5L));

        assertThat(fake.calls).hasValue(callsBefore); // до сервісу B виклик не дійшов
        assertThat(breaker().getState()).isEqualTo(CircuitBreaker.State.OPEN);
        // fallback-виняток НЕ є звичайною помилкою виконання клієнта
        assertThat(rejected).isNotInstanceOf(NotificationUnavailableException.class);
    }

    @Test
    void notFound_isNotCountedAsFailure() {
        fake.behavior = n -> new NotificationNotFoundException("немає");

        for (int i = 0; i < 10; i++) {
            assertThrows(NotificationNotFoundException.class, () -> gateway.latestFor(5L));
        }

        assertThat(breaker().getState()).isEqualTo(CircuitBreaker.State.CLOSED);
        assertThat(breaker().getMetrics().getNumberOfFailedCalls()).isZero();
    }

    @Test
    void afterWaitDuration_circuitAllowsProbeCallsAndClosesWhenTheySucceed() {
        openCircuit();

        await().atMost(3, TimeUnit.SECONDS)
                .until(() -> breaker().getState() == CircuitBreaker.State.HALF_OPEN);
        fake.behavior = n -> null; // сервіс B знову працює
        gateway.latestFor(5L);
        gateway.latestFor(5L); // 2 пробних виклики з успіхом

        assertThat(breaker().getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }

    @Test
    void circuitStateChange_isLogged() {
        openCircuit();

        boolean logged = appender.list.stream()
                .anyMatch(e -> e.getFormattedMessage().contains("[CB]")
                        && e.getFormattedMessage().contains("CLOSED -> OPEN"));
        assertThat(logged).isTrue();
    }
}
