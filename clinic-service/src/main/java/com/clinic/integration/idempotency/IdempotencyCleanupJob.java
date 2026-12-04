package com.clinic.integration.idempotency;

import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Запланований метод: видаляє ключі ідемпотентності, старші за період зберігання.
 *
 * @SchedulerLock: у кожен момент часу метод працює лише на ОДНОМУ інстансі.
 *  - lockAtMostFor: страховка, якщо інстанс "помре" з блокуванням (блокування саме знімається);
 *  - lockAtLeastFor: мінімальний час утримання, щоб швидкий метод не виконали двічі підряд на двох інстансах.
 */
@Slf4j
@Component
public class IdempotencyCleanupJob {

    private final IdempotencyRecordRepository repository;
    private final Clock clock;
    private final Duration retention;
    private final int port;

    public IdempotencyCleanupJob(IdempotencyRecordRepository repository,
                                 Clock clock,
                                 @Value("${clinic.idempotency.retention:PT24H}") Duration retention,
                                 @Value("${server.port:8080}") int port) {
        this.repository = repository;
        this.clock = clock;
        this.retention = retention;
        this.port = port;
    }

    @Scheduled(fixedDelayString = "${clinic.idempotency.cleanup-interval:PT10S}")
    @SchedulerLock(name = "idempotencyCleanup", lockAtMostFor = "PT1M", lockAtLeastFor = "PT5S")
    public void cleanup() {
        LocalDateTime cutoff = LocalDateTime.now(clock).minus(retention);
        int removed = repository.deleteOlderThan(cutoff);
        log.info("[SCHEDULER] idempotency cleanup executed on instance with port {}: removed {} expired keys",
                port, removed);
    }
}
