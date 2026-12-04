package com.clinic.audit;

import com.clinic.security.SecurityUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class AuditingConfig {
    public static final String SYSTEM_IMPORT = "SYSTEM_CSV_IMPORT";

    @Bean
    public AuditorAware<String> auditorProvider(SecurityUtils securityUtils) {
        return () -> {
            if (ImportActorContext.isImport()) return Optional.of(SYSTEM_IMPORT);
            String current = securityUtils.getCurrentUserId();
            // Відсутній Authentication або anonymous-користувач — окремий системний автор.
            if (current == null || current.isBlank() || "anonymousUser".equals(current)) {
                return Optional.of("SYSTEM");
            }
            return Optional.of(current);
        };
    }
}
