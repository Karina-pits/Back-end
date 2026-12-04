package com.clinic.entity;

import jakarta.persistence.*;
<<<<<<< HEAD
import com.clinic.audit.AuditableEntity;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
=======
>>>>>>> d691b4d755bd2595ac42562dc5d790cd5b5cb0cf
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
<<<<<<< HEAD
@Audited
=======
>>>>>>> d691b4d755bd2595ac42562dc5d790cd5b5cb0cf
@Table(name = "department")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
<<<<<<< HEAD
public class Department extends AuditableEntity {
=======
public class Department {
>>>>>>> d691b4d755bd2595ac42562dc5d790cd5b5cb0cf

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

<<<<<<< HEAD
    @NotAudited // Опис відділення не є цінним для відновлення історії.
=======
>>>>>>> d691b4d755bd2595ac42562dc5d790cd5b5cb0cf
    @Column(length = 500)
    private String description;

    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, orphanRemoval = false)
    @Builder.Default
    private List<Doctor> doctors = new ArrayList<>();
}
