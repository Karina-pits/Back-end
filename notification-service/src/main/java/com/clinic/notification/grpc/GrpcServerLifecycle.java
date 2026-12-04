package com.clinic.notification.grpc;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * gRPC-сервер запускається й зупиняється разом із застосунком (SmartLifecycle).
 * За замовчуванням ВИМКНЕНИЙ: без notification.grpc.enabled=true цього біна немає взагалі.
 * Порт береться з notification.grpc.port.
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "notification.grpc", name = "enabled", havingValue = "true")
public class GrpcServerLifecycle implements SmartLifecycle {

    private final NotificationGrpcService grpcService;
    private final int port;
    private volatile Server server;

    public GrpcServerLifecycle(NotificationGrpcService grpcService,
                               @Value("${notification.grpc.port:9090}") int port) {
        this.grpcService = grpcService;
        this.port = port;
    }

    @Override
    public void start() {
        try {
            server = ServerBuilder.forPort(port).addService(grpcService).build().start();
            log.info("[GRPC] server started on port {}", server.getPort());
        } catch (IOException e) {
            throw new IllegalStateException("Не вдалося запустити gRPC-сервер на порту " + port, e);
        }
    }

    @Override
    public void stop() {
        Server current = server;
        if (current == null) {
            return;
        }
        current.shutdown();
        try {
            if (!current.awaitTermination(5, TimeUnit.SECONDS)) {
                current.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            current.shutdownNow();
        }
        server = null;
        log.info("[GRPC] server stopped");
    }

    @Override
    public boolean isRunning() {
        Server current = server;
        return current != null && !current.isShutdown();
    }

    /** Фактичний порт (корисно, коли в налаштуваннях 0 = будь-який вільний). */
    public int getPort() {
        Server current = server;
        return current == null ? port : current.getPort();
    }
}
