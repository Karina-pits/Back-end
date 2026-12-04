package com.clinic.batch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ImportFileRepository extends JpaRepository<ImportFileRecord,Long> {
    Optional<ImportFileRecord> findByFileHash(String fileHash);
}
