package com.clinic.integration.idempotency;

import java.util.Optional;

/**
 * Сховище ключів ідемпотентності. Ключ завжди прив'язаний до користувача:
 * однаковий Idempotency-Key від двох різних користувачів це два окремі запити.
 */
public interface IdempotencyStore {

    enum Claim { CLAIMED, DUPLICATE }

    record StoredResponse(int status, String contentType, String body) {
    }

    /** Атомарно "займає" ключ. DUPLICATE, якщо цей користувач уже використовував такий ключ. */
    Claim tryClaim(String userId, String key);

    /** Збережена відповідь; порожньо, якщо ключа немає або запит ще обробляється. */
    Optional<StoredResponse> findCompleted(String userId, String key);

    /** Зберігає відповідь на перший запит. */
    void complete(String userId, String key, StoredResponse response);

    /** Звільняє ключ (відповідь 5xx не зберігається: клієнт може повторити запит). */
    void release(String userId, String key);
}
