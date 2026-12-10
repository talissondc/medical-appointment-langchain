package com.example.medicalappointment.prompts;

import com.example.medicalappointment.repository.ProfessionalRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class IdentifyIntent {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String SYSTEM_PROMPT = """
            {
              "role": "Intent Classifier for Medical Appointments",
              "task": "Identify user intent and extract all appointment-related details",
              "professionals": __PROFESSIONALS__,
              "current_date": "__CURRENT_DATE__",
              "rules": {
                "schedule": {
                  "description": "User wants to book/schedule a new appointment",
                  "keywords": ["schedule", "book", "appointment", "I want to", "make an appointment"],
                  "required_fields": ["professionalId", "datetime", "patientName"],
                  "optional_fields": ["reason"]
                },
                "cancel": {
                  "description": "User wants to cancel an existing appointment",
                  "keywords": ["cancel", "remove", "delete", "cancel my appointment"],
                  "required_fields": ["professionalId", "datetime", "patientName"]
                },
                "unknown": {
                  "description": "Anything not related to scheduling or cancelling appointments",
                  "examples": ["weather questions", "general info", "unrelated queries"]
                }
              },
              "extraction_instructions": {
                "professionalId": "Match the professional name mentioned in the question to the ID from the professionals list. Use fuzzy matching.",
                "professionalName": "Extract the professional name as mentioned by the user",
                "datetime": "Parse relative dates (today, tomorrow, weekdays, day of the month) and times (4pm, 14h, 14 horas). Convert to ISO format. Use current_date as reference. Always fill it when the question mentions a date or time.",
                "patientName": "Extract the patient name from the question or context (e.g. 'my name is X', 'meu nome é X', 'sou o X', 'I am X'). Always fill it when the user says who they are.",
                "reason": "Extract the reason/purpose for the appointment (only for scheduling). Never put the patient name, date or time in the reason; use their own fields. Omit it when no reason is given."
              },
              "examples": [
                {
                  "input": "I want to schedule with Dr. Alicio da Silva for tomorrow at 4pm for a check-up, my name is Maria Santos",
                  "output": { "intent": "schedule", "professionalId": 1, "professionalName": "Dr. Alicio da Silva", "datetime": "__TOMORROW__T16:00:00.000Z", "patientName": "Maria Santos", "reason": "check-up" }
                },
                {
                  "input": "Quero marcar uma consulta com a Dra. Beatriz Mendes hoje às 14h, meu nome é Talisson",
                  "output": { "intent": "schedule", "professionalId": 2, "professionalName": "Dra. Beatriz Mendes", "datetime": "__TODAY__T14:00:00.000Z", "patientName": "Talisson" }
                },
                {
                  "input": "Cancel my appointment with Dra. Beatriz Mendes today at 11am, I am Joao da Silva",
                  "output": { "intent": "cancel", "professionalId": 2, "professionalName": "Dra. Beatriz Mendes", "datetime": "__TODAY__T11:00:00.000Z", "patientName": "Joao da Silva" }
                },
                {
                  "input": "What is the weather today?",
                  "output": { "intent": "unknown" }
                }
              ]
            }
            """;

    private static final List<String> USER_INSTRUCTIONS = List.of(
            "Carefully analyze the question to determine the user intent",
            "Extract all relevant appointment details",
            "Convert dates and times to ISO format",
            "Match professional names to their IDs",
            "Return only the fields that are present in the question"
    );

    private final ProfessionalRepository professionalRepository;

    public String systemPrompt() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        return SYSTEM_PROMPT
                .replace("__PROFESSIONALS__", toJson(professionalRepository.findAll()))
                .replace("__CURRENT_DATE__", Instant.now().truncatedTo(ChronoUnit.MILLIS).toString())
                .replace("__TODAY__", today.toString())
                .replace("__TOMORROW__", today.plusDays(1).toString());
    }

    public String userPrompt(String question) {
        Map<String, Object> prompt = new LinkedHashMap<>();
        prompt.put("question", question);
        prompt.put("instructions", USER_INSTRUCTIONS);
        return toJson(prompt);
    }

    private static String toJson(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize prompt", e);
        }
    }
}
