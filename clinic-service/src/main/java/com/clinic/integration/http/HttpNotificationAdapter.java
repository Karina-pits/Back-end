package com.clinic.integration.http;

import com.clinic.common.dto.NotificationInfoDto;
import com.clinic.common.dto.NotificationStatsDto;
import com.clinic.integration.exception.NotificationNotFoundException;
import com.clinic.integration.exception.NotificationUnavailableException;
import com.clinic.integration.port.NotificationGateway;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.util.List;
import java.util.function.Supplier;

/**
 * Адаптер №1 до портів: працює через REST. Усі винятки Spring (RestClientException та ін.)
 * перетворюються на власні, решта застосунку їх ніколи не бачить.
 * Тайм-аути задає RestClient, який створює NotificationClientConfig.
 */
public class HttpNotificationAdapter implements NotificationGateway {

    private final NotificationRestApi api;

    public HttpNotificationAdapter(RestClient restClient) {
        this.api = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(NotificationRestApi.class);
    }

    @Override
    public NotificationInfoDto latestFor(Long appointmentId) {
        return call(() -> api.latest(appointmentId), "сповіщення для запису " + appointmentId);
    }

    @Override
    public List<NotificationInfoDto> historyFor(Long appointmentId) {
        return call(() -> api.history(appointmentId), "історію сповіщень запису " + appointmentId);
    }

    @Override
    public NotificationStatsDto currentStats() {
        return call(api::stats, "статистику сповіщень");
    }

    private <T> T call(Supplier<T> action, String what) {
        try {
            return action.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotificationNotFoundException("Не знайдено: " + what);
        } catch (RestClientException e) {
            // з'єднання відмовлено, тайм-аут, 5xx, будь-який інший статус
            throw new NotificationUnavailableException("Сервіс сповіщень недоступний (HTTP): " + what, e);
        }
    }
}
