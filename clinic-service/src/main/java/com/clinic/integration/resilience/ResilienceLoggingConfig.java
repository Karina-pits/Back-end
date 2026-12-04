package com.clinic.integration.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.core.registry.EntryAddedEvent;
import io.github.resilience4j.core.registry.EntryRemovedEvent;
import io.github.resilience4j.core.registry.EntryReplacedEvent;
import io.github.resilience4j.core.registry.RegistryEventConsumer;
import io.github.resilience4j.retry.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Підписується на події Resilience4j: окремий запис у лозі для кожної повторної спроби
 * та для кожної зміни стану автоматичного вимикача.
 */
@Slf4j
@Configuration
public class ResilienceLoggingConfig {

    @Bean
    public RegistryEventConsumer<Retry> retryLoggingConsumer() {
        return new RegistryEventConsumer<Retry>() {
            @Override
            public void onEntryAddedEvent(EntryAddedEvent<Retry> event) {
                event.getAddedEntry().getEventPublisher()
                        .onRetry(e -> log.warn("[RETRY] {} retry #{} after failure: {} (next attempt in {} ms)",
                                e.getName(), e.getNumberOfRetryAttempts(), e.getLastThrowable(),
                                e.getWaitInterval().toMillis()))
                        .onError(e -> log.error("[RETRY] {} gave up after {} retries: {}",
                                e.getName(), e.getNumberOfRetryAttempts(), e.getLastThrowable()));
            }

            @Override
            public void onEntryRemovedEvent(EntryRemovedEvent<Retry> event) {
            }

            @Override
            public void onEntryReplacedEvent(EntryReplacedEvent<Retry> event) {
            }
        };
    }

    @Bean
    public RegistryEventConsumer<CircuitBreaker> circuitBreakerLoggingConsumer() {
        return new RegistryEventConsumer<CircuitBreaker>() {
            @Override
            public void onEntryAddedEvent(EntryAddedEvent<CircuitBreaker> event) {
                event.getAddedEntry().getEventPublisher()
                        .onStateTransition(e -> log.warn("[CB] {} {} -> {}", e.getCircuitBreakerName(),
                                e.getStateTransition().getFromState(), e.getStateTransition().getToState()))
                        .onCallNotPermitted(e -> log.warn("[CB] {} call rejected: circuit is open",
                                e.getCircuitBreakerName()));
            }

            @Override
            public void onEntryRemovedEvent(EntryRemovedEvent<CircuitBreaker> event) {
            }

            @Override
            public void onEntryReplacedEvent(EntryReplacedEvent<CircuitBreaker> event) {
            }
        };
    }
}
