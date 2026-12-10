package com.example.medicalappointment.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MessageDetails(
        String professionalName,
        String datetime,
        String patientName,
        String error
) {
}
