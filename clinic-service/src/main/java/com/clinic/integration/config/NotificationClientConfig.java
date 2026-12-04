package com.clinic.integration.config;

import com.clinic.integration.grpc.GrpcNotificationAdapter;
import com.clinic.integration.http.HttpNotificationAdapter;
import com.clinic.integration.port.NotificationGateway;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.util.Locale;

/**
 * Вибір адаптера: integration.notification.client = http | grpc.
 * Будь-яке інше значення, і застосунок ПРИПИНЯЄ роботу під час запуску
 * (виняток при створенні біна), а не обирає адаптер "мовчки".
 * Створюється лише ОДИН адаптер: другий (і його канал) не створюється взагалі.
 */
@Configuration
@EnableConfigurationProperties(NotificationClientProperties.class)
public class NotificationClientConfig {

    @Bean
    public NotificationGateway notificationGateway(NotificationClientProperties properties) {
        String client = properties.client() == null ? "" : properties.client().trim().toLowerCase(Locale.ROOT);
        return switch (client) {
            case "http" -> new HttpNotificationAdapter(createRestClient(properties.rest()));
            case "grpc" -> new GrpcNotificationAdapter(properties.grpc().target(), properties.grpc().deadline());
            default -> throw new IllegalStateException("Невідоме значення integration.notification.client='"
                    + properties.client() + "'. Допустимі значення: http, grpc");
        };
    }

    /** RestClient з ЯВНИМИ тайм-аутами на встановлення з'єднання і читання відповіді (із конфігурації). */
    public static RestClient createRestClient(NotificationClientProperties.Rest rest) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) rest.connectTimeout().toMillis());
        factory.setReadTimeout((int) rest.readTimeout().toMillis());
        return RestClient.builder()
                .baseUrl(rest.baseUrl())
                .requestFactory(factory)
                .build();
    }
}
