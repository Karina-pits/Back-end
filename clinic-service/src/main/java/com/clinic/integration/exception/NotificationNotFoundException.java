package com.clinic.integration.exception;

/**
 * Запитаних даних у сервісі сповіщень немає (HTTP 404 або gRPC NOT_FOUND). Відповідь клієнту: 404.
 */
public class NotificationNotFoundException extends RuntimeException {

    public NotificationNotFoundException(String message) {
        super(message);
    }
}
