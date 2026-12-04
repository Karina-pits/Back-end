package com.clinic.batch;

import com.clinic.audit.ImportActorContext;
import com.clinic.entity.Patient;
import com.clinic.repository.PatientRepository;
import org.springframework.batch.core.*;
import org.springframework.batch.core.configuration.annotation.*;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.*;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Configuration
@EnableBatchProcessing
public class ImportJobConfig {
    @Value("${clinic.import.chunk-size:50}") private int chunkSize;

    @Bean
    @StepScope
    public FlatFileItemReader<PatientCsvRow> patientCsvReader(@Value("#{jobParameters['filePath']}") String path) {
        FlatFileItemReader<PatientCsvRow> reader = new FlatFileItemReader<>();
        reader.setName("patientCsvReader");
        reader.setResource(new FileSystemResource(path));
        reader.setLinesToSkip(1);
        reader.setLineMapper(patientLineMapper());
        return reader;
    }

    private LineMapper<PatientCsvRow> patientLineMapper() {
        DefaultLineMapper<PatientCsvRow> mapper = new DefaultLineMapper<>();
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer(",");
        tokenizer.setNames("firstName","lastName","dateOfBirth","phone","email");
        mapper.setLineTokenizer(tokenizer);
        mapper.setFieldSetMapper(fs -> {
            String dob = fs.readString("dateOfBirth");
            try {
                return new PatientCsvRow(-1, fs.readString("firstName").trim(),
                    fs.readString("lastName").trim(),
                    dob == null || dob.isBlank() ? null : LocalDate.parse(dob.trim()),
                    fs.readString("phone"), fs.readString("email").trim().toLowerCase());
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Неправильний формат dateOfBirth (очікується yyyy-MM-dd)", ex);
            }
        });
        return (line, lineNumber) -> {
            try {
                PatientCsvRow parsed = mapper.mapLine(line, lineNumber);
                return new PatientCsvRow(lineNumber, parsed.firstName(), parsed.lastName(),
                    parsed.dateOfBirth(), parsed.phone(), parsed.email());
            } catch (Exception ex) {
                throw ex;
            }
        };
    }

    @Bean
    public ItemProcessor<PatientCsvRow, Patient> patientProcessor(PatientRepository repository) {
        return row -> {
            if (row.firstName().isBlank() || row.lastName().isBlank() || row.email().isBlank()
                    || !row.email().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                throw new IllegalArgumentException("Обов'язкові поля відсутні або email некоректний");
            }
            Patient patient = repository.findByEmailIgnoreCase(row.email()).orElseGet(Patient::new);
            boolean isNew = patient.getId() == null;
            if (!isNew && patient.getFirstName().equals(row.firstName())
                    && patient.getLastName().equals(row.lastName())
                    && java.util.Objects.equals(patient.getDateOfBirth(), row.dateOfBirth())
                    && java.util.Objects.equals(patient.getPhone(), row.phone())) {
                return null; // незмінені записи відфільтровуються
            }
            patient.setFirstName(row.firstName());
            patient.setLastName(row.lastName());
            patient.setDateOfBirth(row.dateOfBirth());
            patient.setPhone(row.phone());
            patient.setEmail(row.email());
            return patient;
        };
    }

    @Bean
    public ItemWriter<Patient> patientWriter(PatientRepository repository) {
        return chunk -> repository.saveAll(chunk.getItems());
    }

    @Bean
    public Step patientImportStep(JobRepository jobRepository, PlatformTransactionManager tx,
            FlatFileItemReader<PatientCsvRow> patientCsvReader,
            ItemProcessor<PatientCsvRow,Patient> patientProcessor, ItemWriter<Patient> patientWriter) {
        return new StepBuilder("patientImportStep", jobRepository)
            .<PatientCsvRow,Patient>chunk(chunkSize, tx)
            .reader(patientCsvReader).processor(patientProcessor).writer(patientWriter)
            .faultTolerant().skip(IllegalArgumentException.class).skip(org.springframework.batch.item.file.FlatFileParseException.class).skipLimit(100)
            .listener(new SkipListener<PatientCsvRow,Patient>() {
                @Override public void onSkipInRead(Throwable t) {
                    int line = t instanceof org.springframework.batch.item.file.FlatFileParseException f ? f.getLineNumber() : -1;
                    System.err.println("[CSV SKIP] Рядок " + line + ": " + t.getMessage());
                }
                @Override public void onSkipInProcess(PatientCsvRow row, Throwable t) {
                    System.err.println("[CSV SKIP] Рядок " + row.lineNumber() + ": " + t.getMessage());
                }
                @Override public void onSkipInWrite(Patient row, Throwable t) {
                    System.err.println("[CSV SKIP] Помилка запису пацієнта: " + t.getMessage());
                }
            }).listener(new StepExecutionListener() {
                @Override public void beforeStep(StepExecution stepExecution) { ImportActorContext.start(); }
                @Override public ExitStatus afterStep(StepExecution stepExecution) {
                    ImportActorContext.clear(); return stepExecution.getExitStatus();
                }
            }).build();
    }

    @Bean
    public Job patientImportJob(JobRepository jobRepository, Step patientImportStep) {
        return new JobBuilder("patientCsvImportJob", jobRepository)
                .start(patientImportStep).build();
    }
}
