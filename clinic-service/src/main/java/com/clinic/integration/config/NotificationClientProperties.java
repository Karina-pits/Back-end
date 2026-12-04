package com.clinic.integration.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * Налаштування доступу до notification-service. Значення за замовчуванням підходять
 * для локального запуску з IDE; у Docker їх перевизначають змінні оточення
 * (див. application.yml: NOTIFICATION_CLIENT, NOTIFICATION_REST_URL, NOTIFICATION_GRPC_TARGET).
 *
 * @param client який адаптер використовувати: "http" або "grpc"
 */
@ConfigurationProperties(prefix = "integration.notification")
public record NotificationClientProperties(
        @DefaultValue("http") String client,
        @DefaultValue Rest rest,
        @DefaultValue Grpc grpc) {

    public record Rest(
            @DefaultValue("http://localhost:8082") String baseUrl,
            @DefaultValue("2s") Duration connectTimeout,
            @DefaultValue("3s") Duration readTimeout) {
    }

    public record Grpc(
            @DefaultValue("localhost:9090") String target,
            @DefaultValue("2s") Duration deadline) {
    }
}
