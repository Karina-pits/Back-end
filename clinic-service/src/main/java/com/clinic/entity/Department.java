package com.clinic.entity;

import jakarta.persistence.*;
import com.clinic.audit.AuditableEntity;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Audited
@Table(name = "department")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Department extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @NotAudited // Опис відділення не є цінним для відновлення історії.
    @Column(length = 500)
    private String description;

    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, orphanRemoval = false)
    @Builder.Default
    private List<Doctor> doctors = new ArrayList<>();
}
