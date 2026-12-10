package com.example.medicalappointment.graph.nodes;

import com.example.medicalappointment.graph.GraphState;
import com.example.medicalappointment.model.Intent;
import com.example.medicalappointment.model.MessageDetails;
import com.example.medicalappointment.model.MessageGeneratorData;
import com.example.medicalappointment.model.StructuredResult;
import com.example.medicalappointment.prompts.MessageGenerator;
import com.example.medicalappointment.services.OpenRouterService;
import dev.langchain4j.data.message.AiMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.UnaryOperator;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageGeneratorNode implements UnaryOperator<GraphState> {

    private final OpenRouterService openRouterService;
    private final MessageGenerator prompts;

    @Override
    public GraphState apply(GraphState state) {
        log.info("💬 Generating response message...");

        try {
            String outcome = Boolean.TRUE.equals(state.actionSuccess()) ? "success" : "error";
            Intent intent = state.intent() != null ? state.intent() : Intent.unknown;
            String scenario = intent + "_" + outcome;

            var details = new MessageDetails(
                    state.professionalName(),
                    state.datetime(),
                    state.patientName(),
                    // Tells the LLM why the action failed (e.g. "Horário indisponível", missing fields).
                    // The TS version only sent state.error, so the model had to guess the reason.
                    state.actionError() != null ? state.actionError() : state.error()
            );

            StructuredResult<MessageGeneratorData> result = openRouterService.generateStructured(
                    prompts.systemPrompt(),
                    prompts.userPrompt(scenario, details),
                    MessageGeneratorData.class
            );

            if (!result.success()) {
                log.warn("⚠️  Message generation failed: {}", result.error());
                return state.withMessage(AiMessage.from("Desculpe, errei!"));
            }

            log.info("✅ Message generated: {}", result.data().message());
            return state.withMessage(AiMessage.from(result.data().message()));
        } catch (Exception e) {
            log.error("❌ Error in messageGenerator node", e);
            return state.withMessage(AiMessage.from("An error occurred while processing your request."));
        }
    }
}
