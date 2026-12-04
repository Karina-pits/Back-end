package com.clinic.integration.idempotency;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Зберігає ключі в таблиці idempotency_record. "Займання" ключа це INSERT з унікальним
 * обмеженням (user_id, idempotency_key): при гонці двох запитів переможе рівно один,
 * другий отримає DataIntegrityViolationException, тобто DUPLICATE.
 * Кожен виклик репозиторію виконується у власній короткій транзакції.
 */
@Component
@RequiredArgsConstructor
public class JpaIdempotencyStore implements IdempotencyStore {

    private final IdempotencyRecordRepository repository;
    private final Clock clock;

    @Override
    public Claim tryClaim(String userId, String key) {
        try {
            repository.saveAndFlush(IdempotencyRecord.inProgress(userId, key, LocalDateTime.now(clock)));
            return Claim.CLAIMED;
        } catch (DataIntegrityViolationException e) {
            return Claim.DUPLICATE;
        }
    }

    @Override
    public Optional<StoredResponse> findCompleted(String userId, String key) {
        return repository.findByUserIdAndIdempotencyKey(userId, key)
                .filter(IdempotencyRecord::isCompleted)
                .map(r -> new StoredResponse(r.getResponseStatus(), r.getContentType(), r.getResponseBody()));
    }

    @Override
    public void complete(String userId, String key, StoredResponse response) {
        repository.findByUserIdAndIdempotencyKey(userId, key).ifPresent(record -> {
            record.complete(response.status(), response.contentType(), response.body());
            repository.save(record);
        });
    }

    @Override
    public void release(String userId, String key) {
        repository.deleteByUserIdAndIdempotencyKey(userId, key);
    }
}
