package com.clinic.batch;

import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/admin/imports")
public class CsvImportController {
    private final JobLauncher launcher;
    private final Job job;
    private final JobExplorer explorer;
    private final ImportFileRepository files;
    private final Path uploadDir;

    public CsvImportController(@Qualifier("asyncJobLauncher") JobLauncher asyncJobLauncher, Job patientImportJob,
            JobExplorer explorer, ImportFileRepository files,
            @Value("${clinic.import.upload-dir:./uploads}") String uploadDir) {
        this.launcher=asyncJobLauncher; this.job=patientImportJob; this.explorer=explorer;
        this.files=files; this.uploadDir=Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String,Object>> start(@RequestParam("file") MultipartFile file,
                                                     @RequestParam(defaultValue="false") boolean force) throws Exception {
        if (file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Файл порожній");
        String original = file.getOriginalFilename();
        if (original == null || original.isBlank() || original.contains("/") || original.contains("\\")
                || !Paths.get(original).getFileName().toString().equals(original)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Некоректне ім'я файлу");
        }
        if (!original.toLowerCase(Locale.ROOT).endsWith(".csv"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Потрібен CSV-файл");

        byte[] bytes = file.getBytes();
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        Optional<ImportFileRecord> previous = files.findByFileHash(hash);
        if (previous.isPresent() && !force)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Цей файл уже імпортувався. Для повторного запуску передайте force=true.");

        Files.createDirectories(uploadDir);
        Path destination = uploadDir.resolve(UUID.randomUUID() + ".csv").normalize();
        if (!destination.startsWith(uploadDir)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Недозволений шлях");
        Files.write(destination, bytes);

        ImportFileRecord record = previous.orElseGet(() -> new ImportFileRecord(hash, original));
        JobParameters params = new JobParametersBuilder()
                .addString("filePath", destination.toString())
                .addString("fileHash", hash)
                .addString("triggeredBy", "SYSTEM_CSV_IMPORT")
                .addLong("requestedAt", System.currentTimeMillis())
                .toJobParameters();
        JobExecution execution;
        try {
            execution = launcher.run(job, params);
        } catch (JobExecutionAlreadyRunningException | JobRestartException |
                 JobInstanceAlreadyCompleteException | JobParametersInvalidException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage());
        }
        record.setJobExecutionId(execution.getId());
        files.save(record);

        return ResponseEntity.accepted().body(Map.of(
                "executionId", execution.getId(), "status", execution.getStatus().toString(),
                "file", original, "force", force));
    }

    @GetMapping("/{executionId}")
    public Map<String,Object> status(@PathVariable Long executionId) {
        JobExecution execution = explorer.getJobExecution(executionId);
        if (execution == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Імпорт не знайдено");
        StepExecution step = execution.getStepExecutions().stream().findFirst().orElse(null);
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("executionId", executionId);
        result.put("status", execution.getStatus().toString());
        result.put("exitStatus", execution.getExitStatus().getExitCode());
        result.put("startTime", execution.getStartTime());
        result.put("endTime", execution.getEndTime());
        result.put("read", step == null ? 0 : step.getReadCount());
        result.put("write", step == null ? 0 : step.getWriteCount());
        result.put("filter", step == null ? 0 : step.getFilterCount());
        result.put("skip", step == null ? 0 : step.getSkipCount());
        return result;
    }
}
