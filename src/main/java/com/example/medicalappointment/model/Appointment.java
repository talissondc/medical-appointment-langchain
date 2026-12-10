package com.example.medicalappointment.model;

import java.time.LocalDateTime;

public record Appointment(LocalDateTime date, String patientName, String reason, long professionalId) {
}
