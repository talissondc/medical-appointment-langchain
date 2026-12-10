package com.example.medicalappointment.model;

import dev.langchain4j.model.output.structured.Description;

public record MessageGeneratorData(
        @Description("Clear, friendly message for the user") String message
) {
}
