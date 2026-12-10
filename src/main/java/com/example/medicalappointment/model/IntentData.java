package com.example.medicalappointment.model;

import dev.langchain4j.model.output.structured.Description;

public record IntentData(
        @Description("The user intent") Intent intent,
        @Description("ID of the medical professional") Long professionalId,
        @Description("Name of the medical professional") String professionalName,
        @Description("Appointment date and time in ISO format") String datetime,
        @Description("Patient name extracted from question") String patientName,
        @Description("Reason for appointment (for scheduling)") String reason
) {
}
