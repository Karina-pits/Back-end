package com.clinic.integration.resilience;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.integration.exception.NotificationCircuitOpenException;
import com.clinic.integration.port.NotificationGateway;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ДЕКОРАТОР порту: реалізує той самий інтерфейс, що й застосунок, огортає справжній клієнт
 * (HTTP або gRPC адаптер з лаби №9) і додає стійкість. Контролери та сервіси не змінюються
 * і не знають про типи Resilience4j: вони отримують саме цей бін, бо він @Primary.
 *
 * Порядок застосування (від зовнішнього до внутрішнього): Retry -> CircuitBreaker -> клієнт.
 *  - Retry повторює лише тимчасові помилки (NotificationUnavailableException);
 *    "не знайдено" не повторюється. Параметри в application.yml.
 *  - CircuitBreaker розмикається після серії збоїв; "не знайдено" збоєм не вважається.
 *  - Fallback перетворює відхилений виклик (CallNotPermittedException) на власний
 *    NotificationCircuitOpenException, який обробник винятків віддає як 503.
 */
@Component
@Primary
public class ResilientNotificationGateway implements NotificationGateway {

    static final String INSTANCE = "notification";

    private final NotificationGateway delegate;

    public ResilientNotificationGateway(@Qualifier("notificationGateway") NotificationGateway delegate) {
        this.delegate = delegate;
    }

    @Override
    @Retry(name = INSTANCE)
    @CircuitBreaker(name = INSTANCE, fallbackMethod = "latestRejected")
    public NotificationInfoDto latestFor(Long appointmentId) {
        return delegate.latestFor(appointmentId);
    }

    @Override
    @Retry(name = INSTANCE)
    @CircuitBreaker(name = INSTANCE, fallbackMethod = "historyRejected")
    public List<NotificationInfoDto> historyFor(Long appointmentId) {
        return delegate.historyFor(appointmentId);
    }

    @Override
    @Retry(name = INSTANCE)
    @CircuitBreaker(name = INSTANCE, fallbackMethod = "statsRejected")
    public NotificationStatsDto currentStats() {
        return delegate.currentStats();
    }

    // ---- fallback-методи: спрацьовують лише для CallNotPermittedException (вимикач розімкнений) ----

    private NotificationInfoDto latestRejected(Long appointmentId, CallNotPermittedException ex) {
        throw rejected(ex);
    }

    private List<NotificationInfoDto> historyRejected(Long appointmentId, CallNotPermittedException ex) {
        throw rejected(ex);
    }

    private NotificationStatsDto statsRejected(CallNotPermittedException ex) {
        throw rejected(ex);
    }

    private static NotificationCircuitOpenException rejected(CallNotPermittedException ex) {
        return new NotificationCircuitOpenException(
                "Сервіс сповіщень тимчасово не приймає запити: спрацював захисний вимикач (circuit breaker). "
                        + "Спробуйте через кілька секунд", ex);
    }
}
