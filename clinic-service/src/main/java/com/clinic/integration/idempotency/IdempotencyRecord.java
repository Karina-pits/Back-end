package com.clinic.integration.idempotency;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Запис про ключ ідемпотентності. Унікальна пара (user_id, idempotency_key) в БД
 * гарантує, що один користувач не може "зайняти" той самий ключ двічі.
 */
@Entity
@Table(name = "idempotency_record")
@Getter
@NoArgsConstructor
public class IdempotencyRecord {

    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String COMPLETED = "COMPLETED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "idempotency_key", nullable = false)
    private String idempotencyKey;

    @Column(nullable = false)
    private String state;

    @Column(name = "response_status")
    private Integer responseStatus;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "response_body")
    private String responseBody;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public static IdempotencyRecord inProgress(String userId, String key, LocalDateTime now) {
        IdempotencyRecord record = new IdempotencyRecord();
        record.userId = userId;
        record.idempotencyKey = key;
        record.state = IN_PROGRESS;
        record.createdAt = now;
        return record;
    }

    public void complete(int status, String contentType, String body) {
        this.state = COMPLETED;
        this.responseStatus = status;
        this.contentType = contentType;
        this.responseBody = body;
    }

    public boolean isCompleted() {
        return COMPLETED.equals(state);
    }
}
