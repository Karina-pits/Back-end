package com.clinic.integration.idempotency;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.annotation.Scheduled;

import java.lang.reflect.Method;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class IdempotencyCleanupJobTest {

    @Mock
    private IdempotencyRecordRepository repository;

    @Test
    void cleanup_isScheduledAndProtectedByShedLock() throws NoSuchMethodException {
        Method method = IdempotencyCleanupJob.class.getMethod("cleanup");

        assertThat(method.isAnnotationPresent(Scheduled.class)).isTrue();
        SchedulerLock lock = method.getAnnotation(SchedulerLock.class);
        assertThat(lock).isNotNull();
        assertThat(lock.name()).isEqualTo("idempotencyCleanup");
        assertThat(lock.lockAtMostFor()).isNotBlank(); // страховка від "мертвого" блокування
    }

    @Test
    void cleanup_removesKeysOlderThanRetention() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-02T10:00:00Z"), ZoneOffset.UTC);
        IdempotencyCleanupJob job = new IdempotencyCleanupJob(repository, clock, Duration.ofHours(24), 8080);

        job.cleanup();

        verify(repository).deleteOlderThan(LocalDateTime.of(2026, 12, 1, 10, 0));
    }
}
