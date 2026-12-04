package com.clinic.batch;

import java.time.LocalDate;

public record PatientCsvRow(int lineNumber, String firstName, String lastName,
                             LocalDate dateOfBirth, String phone, String email) {}
