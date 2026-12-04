package com.clinic.batch;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "csv_import_file", uniqueConstraints = @UniqueConstraint(name="uk_import_hash", columnNames="file_hash"))
public class ImportFileRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name="file_hash", nullable=false, length=64) private String fileHash;
    @Column(name="original_name", nullable=false) private String originalName;
    @Column(name="job_execution_id") private Long jobExecutionId;
    @Column(name="created_at", nullable=false) private Instant createdAt = Instant.now();
    protected ImportFileRecord() {}
    public ImportFileRecord(String fileHash, String originalName) { this.fileHash=fileHash; this.originalName=originalName; }
    public Long getId(){return id;}
    public String getFileHash(){return fileHash;}
    public String getOriginalName(){return originalName;}
    public Long getJobExecutionId(){return jobExecutionId;}
    public void setJobExecutionId(Long id){this.jobExecutionId=id;}
}
