package com.clinic.audit;

import com.clinic.security.SecurityUtils;
import org.hibernate.envers.RevisionListener;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Envers callback: записує автора конкретної ревізії. */
public class AuditRevisionListener implements RevisionListener {
    @Override
    public void newRevision(Object revisionEntity) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String actor = "SYSTEM";
        if (auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getPrincipal())) {
            actor = auth.getName();
        }
        if (ImportActorContext.isImport()) actor = AuditingConfig.SYSTEM_IMPORT;
        ((AuditRevisionEntity) revisionEntity).setUsername(actor);
    }
}
