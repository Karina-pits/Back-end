package com.clinic.integration.exception;

/**
 * Виклик ВІДХИЛЕНО захисним вимикачем (circuit breaker розімкнений): до сервісу сповіщень
 * він навіть не дійшов. Це окремий тип, не підклас NotificationUnavailableException,
 * тому Retry його не повторює, а обробник винятків повертає 503 з окремим поясненням.
 */
public class NotificationCircuitOpenException extends RuntimeException {

    public NotificationCircuitOpenException(String message, Throwable cause) {
        super(message, cause);
    }
}
