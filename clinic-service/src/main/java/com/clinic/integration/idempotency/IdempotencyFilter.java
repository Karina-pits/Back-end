package com.clinic.integration.idempotency;

import com.clinic.integration.idempotency.IdempotencyStore.Claim;
import com.clinic.integration.idempotency.IdempotencyStore.StoredResponse;
import com.clinic.security.SecurityUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Ідемпотентність для POST /api/appointments (створення запису на прийом).
 *
 *  - Без заголовка Idempotency-Key запит працює у звичному режимі.
 *  - Перший запит з ключем виконується, а його відповідь зберігається.
 *  - Повторний запит із тим самим ключем того самого користувача отримує ТУ САМУ відповідь
 *    (заголовок Idempotency-Replayed: true), а об'єкт вдруге не створюється.
 *  - Ключ прив'язаний до користувача: той самий ключ від іншого користувача це інший запит.
 *  - Відповіді 5xx (і необроблені винятки) НЕ зберігаються: ключ звільняється, клієнт може повторити.
 *  - Якщо перший запит із цим ключем ще виконується, відповідь 409.
 *
 * Фільтр має найнижчий пріоритет, тобто працює ПІСЛЯ Spring Security, коли користувач уже відомий.
 */
@Component
@RequiredArgsConstructor
public class IdempotencyFilter extends OncePerRequestFilter {

    public static final String HEADER = "Idempotency-Key";
    public static final String REPLAYED_HEADER = "Idempotency-Replayed";
    private static final String TARGET_PATH = "/api/appointments";

    private final IdempotencyStore store;
    private final SecurityUtils securityUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String key = request.getHeader(HEADER);
        if (!isTarget(request) || key == null || key.isBlank()) {
            chain.doFilter(request, response);
            return;
        }
        String userId = securityUtils.getCurrentUserId();
        if (userId == null) {
            chain.doFilter(request, response);
            return;
        }

        if (store.tryClaim(userId, key) == Claim.DUPLICATE) {
            Optional<StoredResponse> stored = store.findCompleted(userId, key);
            if (stored.isPresent()) {
                replay(response, stored.get());
            } else {
                inProgress(response);
            }
            return;
        }

        ContentCachingResponseWrapper wrapper = new ContentCachingResponseWrapper(response);
        try {
            chain.doFilter(request, wrapper);
        } catch (IOException | ServletException | RuntimeException e) {
            store.release(userId, key);
            throw e;
        }

        if (wrapper.getStatus() >= 500) {
            store.release(userId, key);
        } else {
            store.complete(userId, key, new StoredResponse(wrapper.getStatus(), wrapper.getContentType(),
                    new String(wrapper.getContentAsByteArray(), StandardCharsets.UTF_8)));
        }
        wrapper.copyBodyToResponse();
    }

    private boolean isTarget(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return "POST".equalsIgnoreCase(request.getMethod()) && TARGET_PATH.equals(path);
    }

    private void replay(HttpServletResponse response, StoredResponse stored) throws IOException {
        response.setStatus(stored.status());
        if (stored.contentType() != null) {
            response.setContentType(stored.contentType());
        }
        response.setCharacterEncoding("UTF-8");
        response.setHeader(REPLAYED_HEADER, "true");
        if (stored.body() != null) {
            response.getWriter().write(stored.body());
        }
    }

    private void inProgress(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_CONFLICT);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"status\":409,\"error\":\"Conflict\","
                + "\"message\":\"Запит із цим Idempotency-Key ще обробляється\"}");
    }
}
