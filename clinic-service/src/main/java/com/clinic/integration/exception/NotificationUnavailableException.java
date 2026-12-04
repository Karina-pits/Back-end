package com.clinic.integration.exception;

/**
 * Сервіс сповіщень недоступний: відмова в з'єднанні, перевищення тайм-ауту чи deadline,
 * будь-яка помилка 5xx або статус, відмінний від "не знайдено". Відповідь клієнту: 503.
 */
public class NotificationUnavailableException extends RuntimeException {

    public NotificationUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
