package com.clinic.repository;

import com.clinic.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByKeycloakUserId(String keycloakUserId);
    boolean existsByEmailIgnoreCase(String email);
<<<<<<< HEAD
    Optional<Patient> findByEmailIgnoreCase(String email);
=======
>>>>>>> d691b4d755bd2595ac42562dc5d790cd5b5cb0cf
}
