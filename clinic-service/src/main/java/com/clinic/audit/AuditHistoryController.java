package com.clinic.audit;

import jakarta.persistence.EntityManager;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/admin/audit")
@PreAuthorize("hasRole('ADMIN')")
public class AuditHistoryController {
    private final EntityManager entityManager;
    public AuditHistoryController(EntityManager entityManager) { this.entityManager = entityManager; }

    @GetMapping("/{entity}/{id}")
    public List<Map<String, Object>> history(@PathVariable String entity, @PathVariable Long id) {
        Class<?> type = switch (entity.toLowerCase(Locale.ROOT)) {
            case "patient" -> com.clinic.entity.Patient.class;
            case "doctor" -> com.clinic.entity.Doctor.class;
            case "department" -> com.clinic.entity.Department.class;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Невідома сутність");
        };
        AuditReader reader = AuditReaderFactory.get(entityManager);
        List<Number> revisions = reader.getRevisions(type, id);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Number revision : revisions) {
            Object value = reader.find(type, id, revision);
            AuditRevisionEntity rev = reader.findRevision(AuditRevisionEntity.class, revision);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("revision", revision);
            item.put("revisionTime", Instant.ofEpochMilli(rev.getTimestamp()));
            item.put("author", rev.getUsername());
            item.put("entity", toSafeMap(value));
            result.add(item);
        }
        return result;
    }

    private Map<String, Object> toSafeMap(Object value) {
        Map<String, Object> data = new LinkedHashMap<>();
        if (value instanceof com.clinic.entity.Patient p) {
            data.put("id", p.getId()); data.put("firstName", p.getFirstName());
            data.put("lastName", p.getLastName()); data.put("dateOfBirth", p.getDateOfBirth());
            data.put("email", p.getEmail()); data.put("keycloakUserId", p.getKeycloakUserId());
        } else if (value instanceof com.clinic.entity.Doctor d) {
            data.put("id", d.getId()); data.put("firstName", d.getFirstName());
            data.put("lastName", d.getLastName()); data.put("specialization", d.getSpecialization());
            data.put("keycloakUserId", d.getKeycloakUserId());
        } else if (value instanceof com.clinic.entity.Department d) {
            data.put("id", d.getId()); data.put("name", d.getName());
        }
        if (value instanceof AuditableEntity a) {
            data.put("createdAt", a.getCreatedAt()); data.put("createdBy", a.getCreatedBy());
            data.put("updatedAt", a.getUpdatedAt()); data.put("updatedBy", a.getUpdatedBy());
        }
        return data;
    }
}
