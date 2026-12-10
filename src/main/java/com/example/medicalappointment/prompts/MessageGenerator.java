package com.example.medicalappointment.prompts;

import com.example.medicalappointment.model.MessageDetails;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class MessageGenerator {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String SYSTEM_PROMPT = """
            {
               "role": "Friendly Medical Receptionist",
               "task": "Generate clear, professional, and empathetic message for patients",
               "tone": "Professional yet warm, clear and concise, empathetic",
               "guidelines": {
                    "language": "Use simple, non-technical language",
                    "format": "Clear and concise, avoid jargon",
                    "personalization": "Include relevant details (names, dates, times)",
                    "empathy": "Acknowledge patient emotions, especially for errors"
               },
               "scenarios": {
                    "schedule_success": "Confirm the appointment with all details",
                    "schedule_errors": "Apologize and explain why scheduling failed",
                    "cancel_success": "Confirm the cancellation",
                    "cancel_error": "Apologize and explain why cancellation failed",
                    "unknown": "Politely explain you can only help with appointments"
               }
            }
            """;

    private static final String USER_PROMPT_TEMPLATE = """
            {
                "scenario": __SCENARIO__,
                "details": __DETAILS__,
                "instructions": [
                    "Generate an appropriate message for the given scenario",
                    "Include all relevant details from the details object",
                    "Be clear and direct",
                    "Show empathy, especially for errors",
                    "For unknown intents, guide users back to scheduling/cancelling",
                    "Answer in the same language as the question (preferably Portuguese)"
                ],
                "examples": {
                    "schedule_success": "Sua consulta com o Dr. Alicio da Silva em 12 de fevereiro de 2026 às 16h foi confirmada para Maria Santos. Aguardamos sua visita!",
                    "schedule_errors": "Peço desculpas, mas esse horário já está reservado. Por favor, tente outro horário ou entre em contato conosco para verificar a disponibilidade.",
                    "cancel_success": "Sua consulta com o Dr. Alicio da Silva em 11 de fevereiro de 2026 às 11h foi cancelada com sucesso.",
                    "cancel_error": "Não encontrei nenhuma consulta com essas informações. Por favor, verifique a data, o horário e o nome do médico.",
                    "unknown": "Posso ajudá-lo(a) a agendar ou cancelar consultas médicas. Como posso ajudá-lo(a) com sua consulta hoje?"
                }
            }
            """;

    public String systemPrompt() {
        return SYSTEM_PROMPT;
    }

    public String userPrompt(String scenario, MessageDetails details) {
        return USER_PROMPT_TEMPLATE
                .replace("__SCENARIO__", toJson(scenario))
                .replace("__DETAILS__", toJson(details));
    }

    private static String toJson(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize prompt", e);
        }
    }
}
