package com.example.medicalappointment.services;

import com.example.medicalappointment.model.StructuredResult;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.chat.request.ResponseFormatType;
import dev.langchain4j.service.output.JsonSchemas;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenRouterService {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final ChatModel chatModel;

    public <T> StructuredResult<T> generateStructured(String systemPrompt, String userPrompt, Class<T> type) {
        try {
            var schema = JsonSchemas.jsonSchemaFrom(type)
                    .orElseThrow(() -> new IllegalArgumentException("Cannot build a JSON schema for " + type.getName()));

            var request = ChatRequest.builder()
                    .messages(SystemMessage.from(systemPrompt), UserMessage.from(userPrompt))
                    .responseFormat(ResponseFormat.builder()
                            .type(ResponseFormatType.JSON)
                            .jsonSchema(schema)
                            .build())
                    .build();

            var response = chatModel.chat(request);
            String json = response.aiMessage().text();
            // modelName() is the model OpenRouter actually used (it may be a fallback from the "models" list)
            log.debug("LLM reply for {} (model {}): {}", type.getSimpleName(), response.modelName(), json);
            return StructuredResult.ok(MAPPER.readValue(json, type));
        } catch (Exception e) {
            log.error("Error OpenRouterService", e);
            return StructuredResult.failure(e.getMessage() != null ? e.getMessage() : e.toString());
        }
    }
}
