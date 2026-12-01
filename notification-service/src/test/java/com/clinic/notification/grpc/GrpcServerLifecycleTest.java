package com.clinic.notification.grpc;

import com.clinic.notification.service.NotificationQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class GrpcServerLifecycleTest {

    @Configuration
    static class StubConfig {
        @Bean
        NotificationGrpcService grpcService() {
            return new NotificationGrpcService(mock(NotificationQueryService.class));
        }
    }

    private final ApplicationContextRunner runner =
            new ApplicationContextRunner().withUserConfiguration(GrpcServerLifecycle.class, StubConfig.class);

    @Test
    void grpcServer_isDisabledByDefault() {
        runner.run(context -> assertThat(context).doesNotHaveBean(GrpcServerLifecycle.class));
    }

    @Test
    void grpcServer_whenEnabled_startsWithContextAndStopsWithIt() {
        AtomicReference<GrpcServerLifecycle> lifecycle = new AtomicReference<>();

        runner.withPropertyValues("notification.grpc.enabled=true", "notification.grpc.port=0")
                .run(context -> {
                    lifecycle.set(context.getBean(GrpcServerLifecycle.class));
                    assertThat(lifecycle.get().isRunning()).isTrue();
                    assertThat(lifecycle.get().getPort()).isPositive();
                });

        // контекст закрито, а отже сервер зупинено
        assertThat(lifecycle.get().isRunning()).isFalse();
    }
}
