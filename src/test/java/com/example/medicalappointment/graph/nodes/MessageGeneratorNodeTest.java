package com.example.medicalappointment.graph.nodes;

import com.example.medicalappointment.graph.GraphState;
import com.example.medicalappointment.model.Intent;
import com.example.medicalappointment.prompts.MessageGenerator;
import com.example.medicalappointment.services.OpenRouterService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class MessageGeneratorNodeTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final AtomicReference<ChatRequest> captured = new AtomicReference<>();

    private MessageGeneratorNode nodeReplying(String reply) {
        ChatModel model = new ChatModel() {
            @Override
            public ChatResponse doChat(ChatRequest request) {
                captured.set(request);
                if (reply == null) throw new IllegalStateException("provider down");
                return ChatResponse.builder().aiMessage(AiMessage.from(reply)).build();
            }
        };
        return new MessageGeneratorNode(new OpenRouterService(model), new MessageGenerator());
    }

    private GraphState.GraphStateBuilder state() {
        return GraphState.builder().messages(List.of(UserMessage.from("Cancele minha consulta")));
    }

    private String sentUserPrompt() {
        return ((UserMessage) captured.get().messages().get(1)).singleText();
    }

    @Test
    void appendsTheGeneratedMessageAfterTheUserMessage() {
        var node = nodeReplying("{\"message\":\"Sua consulta foi cancelada.\"}");

        GraphState result = node.apply(state().intent(Intent.cancel).actionSuccess(true).build());

        assertEquals(2, result.messages().size());
        assertEquals(AiMessage.from("Sua consulta foi cancelada."), result.messages().get(1));
        assertEquals("Sua consulta foi cancelada.", result.lastMessageText());
    }

    @Test
    void buildsTheScenarioFromIntentAndOutcome() throws Exception {
        nodeReplying("{\"message\":\"ok\"}")
                .apply(state().intent(Intent.schedule).actionSuccess(true).professionalName("Dr. X").build());
        JsonNode sent = mapper.readTree(sentUserPrompt());
        assertEquals("schedule_success", sent.get("scenario").asText());
        assertEquals("Dr. X", sent.get("details").get("professionalName").asText());

        nodeReplying("{\"message\":\"ok\"}").apply(state().intent(Intent.cancel).actionSuccess(false).build());
        assertEquals("cancel_error", mapper.readTree(sentUserPrompt()).get("scenario").asText());

        nodeReplying("{\"message\":\"ok\"}").apply(state().build());
        assertEquals("unknown_error", mapper.readTree(sentUserPrompt()).get("scenario").asText());
    }

    @Test
    void tellsTheModelWhyTheActionFailed() throws Exception {
        nodeReplying("{\"message\":\"ok\"}").apply(state().intent(Intent.schedule).actionSuccess(false)
                .actionError("Appointment datetime is required, Patient name is required").build());

        JsonNode details = mapper.readTree(sentUserPrompt()).get("details");
        assertEquals("Appointment datetime is required, Patient name is required", details.get("error").asText());
    }

    @Test
    void fallsBackToTheIntentErrorWhenThereIsNoActionError() throws Exception {
        nodeReplying("{\"message\":\"ok\"}").apply(state().error("provider down").build());

        assertEquals("provider down", mapper.readTree(sentUserPrompt()).get("details").get("error").asText());
    }

    @Test
    void usesApologyWhenGenerationFails() {
        GraphState result = nodeReplying("not json").apply(state().build());

        assertEquals("Desculpe, errei!", result.lastMessageText());
    }

    @Test
    void usesGenericMessageWhenReplyHasNoMessage() {
        GraphState result = nodeReplying("{}").apply(state().build());

        assertEquals("An error occurred while processing your request.", result.lastMessageText());
    }

    @Test
    void worksWithoutPreviousMessages() {
        GraphState result = nodeReplying("{\"message\":\"oi\"}").apply(GraphState.builder().build());

        assertEquals(1, result.messages().size());
        assertEquals("oi", result.lastMessageText());
    }
}
