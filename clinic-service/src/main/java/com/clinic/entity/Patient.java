package com.clinic.entity;

import jakarta.persistence.*;
<<<<<<< HEAD
import com.clinic.audit.AuditableEntity;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
=======
>>>>>>> d691b4d755bd2595ac42562dc5d790cd5b5cb0cf
import lombok.*;

import java.time.LocalDate;

@Entity
<<<<<<< HEAD
@Audited
=======
>>>>>>> d691b4d755bd2595ac42562dc5d790cd5b5cb0cf
@Table(name = "patient")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
<<<<<<< HEAD
public class Patient extends AuditableEntity {
=======
public class Patient {
>>>>>>> d691b4d755bd2595ac42562dc5d790cd5b5cb0cf

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

<<<<<<< HEAD
    @NotAudited // Контактний телефон не є цінним для історії змін профілю.
=======
>>>>>>> d691b4d755bd2595ac42562dc5d790cd5b5cb0cf
    @Column(length = 30)
    private String phone;

    @Column(unique = true, length = 150)
    private String email;


    @Column(name = "keycloak_user_id", length = 100)
    private String keycloakUserId;
}
