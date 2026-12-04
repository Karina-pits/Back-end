package com.clinic.integration.config;

import com.clinic.integration.grpc.GrpcNotificationAdapter;
import com.clinic.integration.http.HttpNotificationAdapter;
import com.clinic.integration.port.NotificationGateway;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationClientConfigTest {

    private final ApplicationContextRunner runner =
            new ApplicationContextRunner().withUserConfiguration(NotificationClientConfig.class);

    @Test
    void clientHttp_createsHttpAdapter() {
        runner.withPropertyValues("integration.notification.client=http").run(context ->
                assertThat(context.getBean(NotificationGateway.class)).isInstanceOf(HttpNotificationAdapter.class));
    }

    @Test
    void clientGrpc_createsGrpcAdapter() {
        runner.withPropertyValues("integration.notification.client=grpc").run(context ->
                assertThat(context.getBean(NotificationGateway.class)).isInstanceOf(GrpcNotificationAdapter.class));
    }

    @Test
    void noProperty_usesDefaultHttpAdapter() {
        runner.run(context ->
                assertThat(context.getBean(NotificationGateway.class)).isInstanceOf(HttpNotificationAdapter.class));
    }

    @Test
    void unknownClient_applicationFailsToStartInsteadOfPickingSilently() {
        runner.withPropertyValues("integration.notification.client=soap").run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure()).hasStackTraceContaining("soap");
        });
    }

    @Test
    void addressesAndTimeouts_areTakenFromProperties() {
        runner.withPropertyValues(
                "integration.notification.rest.base-url=http://notification-service:8082",
                "integration.notification.rest.connect-timeout=1500ms",
                "integration.notification.grpc.target=notification-service:9090",
                "integration.notification.grpc.deadline=750ms").run(context -> {
            NotificationClientProperties properties = context.getBean(NotificationClientProperties.class);
            assertThat(properties.rest().baseUrl()).isEqualTo("http://notification-service:8082");
            assertThat(properties.rest().connectTimeout().toMillis()).isEqualTo(1500);
            assertThat(properties.grpc().target()).isEqualTo("notification-service:9090");
            assertThat(properties.grpc().deadline().toMillis()).isEqualTo(750);
        });
    }
}
