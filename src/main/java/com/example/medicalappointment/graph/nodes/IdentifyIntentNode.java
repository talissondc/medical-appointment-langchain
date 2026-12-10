package com.example.medicalappointment.graph.nodes;

import com.example.medicalappointment.graph.GraphState;
import com.example.medicalappointment.model.Intent;
import com.example.medicalappointment.model.IntentData;
import com.example.medicalappointment.model.StructuredResult;
import com.example.medicalappointment.prompts.IdentifyIntent;
import com.example.medicalappointment.services.OpenRouterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.UnaryOperator;

@Slf4j
@Component
@RequiredArgsConstructor
public class IdentifyIntentNode implements UnaryOperator<GraphState> {

    private final OpenRouterService openRouterService;
    private final IdentifyIntent prompts;

    @Override
    public GraphState apply(GraphState state) {
        log.info("🔍 Identifying intent...");

        try {
            String input = state.lastMessageText();
            if (input == null || input.isBlank()) {
                throw new IllegalArgumentException("No message to identify the intent from");
            }

            StructuredResult<IntentData> result = openRouterService.generateStructured(
                    prompts.systemPrompt(),
                    prompts.userPrompt(input),
                    IntentData.class
            );

            if (!result.success()) {
                log.warn("Intent identification failed: {}", result.error());
                return unknown(state, result.error());
            }

            IntentData data = result.data();
            Intent intent = data.intent() != null ? data.intent() : Intent.unknown;
            log.info("✅ Intent identified: {}", intent);

            return state.toBuilder()
                    .intent(intent)
                    .professionalId(orElse(data.professionalId(), state.professionalId()))
                    .professionalName(orElse(data.professionalName(), state.professionalName()))
                    .datetime(orElse(data.datetime(), state.datetime()))
                    .patientName(orElse(data.patientName(), state.patientName()))
                    .reason(orElse(data.reason(), state.reason()))
                    .build();
        } catch (Exception e) {
            log.error("❌ Error in identifyIntent node", e);
            return unknown(state, e.getMessage() != null ? e.getMessage() : "Intent identification failed");
        }
    }

    private GraphState unknown(GraphState state, String error) {
        return state.toBuilder().intent(Intent.unknown).error(error).build();
    }

    private static <T> T orElse(T value, T fallback) {
        return value != null ? value : fallback;
    }
}
