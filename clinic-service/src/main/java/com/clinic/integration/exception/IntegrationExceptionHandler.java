package com.clinic.integration.exception;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Перетворює власні винятки інтеграції на відповіді 404 і 503. Решта застосунку
 * ніколи не стикається з FeignException / RestClientException / StatusRuntimeException.
 *
 * HIGHEST_PRECEDENCE: цей обробник опитується першим, тож його не "перехоплює"
 * можливий загальний обробник Exception у GlobalExceptionHandler.
 */

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class IntegrationExceptionHandler {

    @ExceptionHandler(NotificationNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(NotificationNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "status", 404,
                "error", "Not Found",
                "message", ex.getMessage()));
    }

    @ExceptionHandler(NotificationUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleUnavailable(NotificationUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .header(HttpHeaders.RETRY_AFTER, "5")
                .body(Map.of(
                        "status", 503,
                        "error", "Service Unavailable",
                        "message", "Сервіс сповіщень тимчасово недоступний. Спробуйте, будь ласка, пізніше"));
    }
    @ExceptionHandler(NotificationCircuitOpenException.class)
    public ResponseEntity<Map<String, Object>> handleCircuitOpen(NotificationCircuitOpenException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .header(HttpHeaders.RETRY_AFTER, "10")
                .body(Map.of("status", 503, "error", "Service Unavailable", "message", ex.getMessage()));
    }
}
