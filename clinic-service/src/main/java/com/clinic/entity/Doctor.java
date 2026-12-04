package com.clinic.entity;

import jakarta.persistence.*;
<<<<<<< HEAD
import com.clinic.audit.AuditableEntity;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import lombok.*;

@Entity
@Audited
=======
import lombok.*;

@Entity
>>>>>>> d691b4d755bd2595ac42562dc5d790cd5b5cb0cf
@Table(name = "doctor")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
<<<<<<< HEAD
public class Doctor extends AuditableEntity {
=======
public class Doctor {
>>>>>>> d691b4d755bd2595ac42562dc5d790cd5b5cb0cf

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, length = 150)
    private String specialization;

<<<<<<< HEAD
    @NotAudited // Email не є критичним атрибутом історії змін лікаря.
=======
>>>>>>> d691b4d755bd2595ac42562dc5d790cd5b5cb0cf
    @Column(unique = true, length = 150)
    private String email;


    @Column(name = "keycloak_user_id", length = 100)
    private String keycloakUserId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;
}
