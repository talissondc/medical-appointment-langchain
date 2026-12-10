package com.example.medicalappointment.services;

import com.example.medicalappointment.model.Intent;
import com.example.medicalappointment.model.IntentData;
import com.example.medicalappointment.model.StructuredResult;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ResponseFormatType;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class OpenRouterServiceTest {

    private final AtomicReference<ChatRequest> captured = new AtomicReference<>();

    private ChatModel replying(String text) {
        return new ChatModel() {
            @Override
            public ChatResponse doChat(ChatRequest request) {
                captured.set(request);
                return ChatResponse.builder().aiMessage(AiMessage.from(text)).build();
            }
        };
    }

    @Test
    void parsesJsonReplyIntoTheRequestedType() {
        var service = new OpenRouterService(replying(
                "{\"intent\":\"cancel\",\"professionalId\":2,\"patientName\":\"Maria\",\"extra\":\"ignored\"}"));

        StructuredResult<IntentData> result = service.generateStructured("sys", "user", IntentData.class);

        assertTrue(result.success());
        assertEquals(Intent.cancel, result.data().intent());
        assertEquals(2L, result.data().professionalId());
        assertEquals("Maria", result.data().patientName());
        assertNull(result.data().reason());
        assertNull(result.error());
    }

    @Test
    void sendsSystemMessageUserMessageAndJsonSchema() {
        new OpenRouterService(replying("{\"intent\":\"unknown\"}"))
                .generateStructured("the system prompt", "the user prompt", IntentData.class);

        ChatRequest request = captured.get();
        assertEquals(SystemMessage.from("the system prompt"), request.messages().get(0));
        assertEquals(UserMessage.from("the user prompt"), request.messages().get(1));
        assertEquals(ResponseFormatType.JSON, request.responseFormat().type());
        assertEquals("IntentData", request.responseFormat().jsonSchema().name());
    }

    @Test
    void returnsFailureWhenReplyIsNotValidJson() {
        var result = new OpenRouterService(replying("not json"))
                .generateStructured("sys", "user", IntentData.class);

        assertFalse(result.success());
        assertNull(result.data());
        assertNotNull(result.error());
    }

    @Test
    void returnsFailureWhenModelCallThrows() {
        ChatModel failing = new ChatModel() {
            @Override
            public ChatResponse doChat(ChatRequest request) {
                throw new IllegalStateException("provider down");
            }
        };

        var result = new OpenRouterService(failing).generateStructured("sys", "user", IntentData.class);

        assertFalse(result.success());
        assertEquals("provider down", result.error());
    }
}
