package com.example.medicalappointment.controller;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChatQuestion(
        @NotNull(message = "question is required")
        @Size(min = 10, message = "question must have at least 10 characters")
        String question
) {
}
