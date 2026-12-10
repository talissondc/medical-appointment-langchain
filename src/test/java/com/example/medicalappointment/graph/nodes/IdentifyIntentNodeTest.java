package com.example.medicalappointment.graph.nodes;

import com.example.medicalappointment.graph.GraphState;
import com.example.medicalappointment.model.Intent;
import com.example.medicalappointment.prompts.IdentifyIntent;
import com.example.medicalappointment.repository.ProfessionalRepository;
import com.example.medicalappointment.services.OpenRouterService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class IdentifyIntentNodeTest {

    private final AtomicReference<ChatRequest> captured = new AtomicReference<>();

    private IdentifyIntentNode nodeReplying(String reply) {
        ChatModel model = new ChatModel() {
            @Override
            public ChatResponse doChat(ChatRequest request) {
                captured.set(request);
                if (reply == null) throw new IllegalStateException("provider down");
                return ChatResponse.builder().aiMessage(AiMessage.from(reply)).build();
            }
        };
        return new IdentifyIntentNode(new OpenRouterService(model), new IdentifyIntent(new ProfessionalRepository()));
    }

    @Test
    void mergesExtractedFieldsIntoState() {
        var node = nodeReplying("{\"intent\":\"cancel\",\"professionalId\":2,"
                + "\"professionalName\":\"Dra. Beatriz Mendes\",\"datetime\":\"2030-05-20T11:00:00.000Z\"}");

        GraphState result = node.apply(GraphState.builder()
                .messages(List.of(UserMessage.from("Cancele minha consulta"))).patientName("Maria").build());

        assertEquals(Intent.cancel, result.intent());
        assertEquals(2L, result.professionalId());
        assertEquals("2030-05-20T11:00:00.000Z", result.datetime());
        assertEquals("Maria", result.patientName()); // not returned by the model, so it is kept
        assertNull(result.error());
    }

    @Test
    void sendsTheMessageInsideTheUserPrompt() {
        nodeReplying("{\"intent\":\"unknown\"}").apply(GraphState.builder().messages(List.of(UserMessage.from("Qual o clima?"))).build());

        String userText = ((UserMessage) captured.get().messages().get(1)).singleText();
        assertTrue(userText.contains("Qual o clima?"));
    }

    @Test
    void missingIntentFromModelBecomesUnknown() {
        GraphState result = nodeReplying("{}").apply(GraphState.builder().messages(List.of(UserMessage.from("oi"))).build());
        assertEquals(Intent.unknown, result.intent());
    }

    @Test
    void llmFailureBecomesUnknownWithError() {
        GraphState result = nodeReplying(null).apply(GraphState.builder().messages(List.of(UserMessage.from("oi"))).build());

        assertEquals(Intent.unknown, result.intent());
        assertEquals("provider down", result.error());
    }

    @Test
    void emptyMessageBecomesUnknownWithErrorAndSkipsTheLlm() {
        GraphState result = nodeReplying("{}").apply(GraphState.builder().build());

        assertEquals(Intent.unknown, result.intent());
        assertNotNull(result.error());
        assertNull(captured.get());
    }
}
