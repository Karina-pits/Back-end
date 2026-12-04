package com.clinic.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.envers.RevisionEntity;
import org.hibernate.envers.RevisionNumber;
import org.hibernate.envers.RevisionTimestamp;

import java.time.Instant;

@Entity
@Table(name = "revinfo")
@RevisionEntity(AuditRevisionListener.class)
public class AuditRevisionEntity {
    @jakarta.persistence.Id
    @jakarta.persistence.GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @jakarta.persistence.Column(name = "rev")
    @RevisionNumber
    private int id;

    @jakarta.persistence.Column(name = "revtstmp")
    @RevisionTimestamp
    private long timestamp;

    @Column(name = "username", length = 150)
    private String username;

    public int getId() { return id; }
    public long getTimestamp() { return timestamp; }
    public String getUsername() { return username; }
    public Instant getRevisionTime() { return Instant.ofEpochMilli(timestamp); }
    public void setUsername(String username) { this.username = username; }
}
