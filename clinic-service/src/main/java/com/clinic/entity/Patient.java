package com.clinic.entity;

import jakarta.persistence.*;
import com.clinic.audit.AuditableEntity;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import lombok.*;

import java.time.LocalDate;

@Entity
@Audited
@Table(name = "patient")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @NotAudited // Контактний телефон не є цінним для історії змін профілю.
    @Column(length = 30)
    private String phone;

    @Column(unique = true, length = 150)
    private String email;


    @Column(name = "keycloak_user_id", length = 100)
    private String keycloakUserId;
}
