package com.clinic.entity;

import jakarta.persistence.*;
import com.clinic.audit.AuditableEntity;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import lombok.*;

@Entity
@Audited
@Table(name = "doctor")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, length = 150)
    private String specialization;

    @NotAudited // Email не є критичним атрибутом історії змін лікаря.
    @Column(unique = true, length = 150)
    private String email;


    @Column(name = "keycloak_user_id", length = 100)
    private String keycloakUserId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;
}
