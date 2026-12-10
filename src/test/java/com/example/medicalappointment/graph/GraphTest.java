package com.example.medicalappointment.graph;

import com.example.medicalappointment.graph.nodes.CancellerNode;
import com.example.medicalappointment.graph.nodes.IdentifyIntentNode;
import com.example.medicalappointment.graph.nodes.MessageGeneratorNode;
import com.example.medicalappointment.graph.nodes.SchedulerNode;
import com.example.medicalappointment.prompts.IdentifyIntent;
import com.example.medicalappointment.prompts.MessageGenerator;
import com.example.medicalappointment.repository.AppointmentRepository;
import com.example.medicalappointment.repository.ProfessionalRepository;
import com.example.medicalappointment.services.AppointmentService;
import com.example.medicalappointment.services.OpenRouterService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Runs the whole graph with a fake LLM that answers according to which prompt it receives. */
class GraphTest {

    private final List<String> userPrompts = new ArrayList<>();
    private final AppointmentService appointments = new AppointmentService(new AppointmentRepository());
    private final LocalDateTime slot = LocalDateTime.of(2030, 5, 20, 16, 0);

    private Graph graph(String intentReply, String messageReply) {
        ChatModel fake = new ChatModel() {
            @Override
            public ChatResponse doChat(ChatRequest request) {
                String system = ((SystemMessage) request.messages().get(0)).text();
                userPrompts.add(((UserMessage) request.messages().get(1)).singleText());
                String reply = system.contains("Intent Classifier") ? intentReply : messageReply;
                if (reply == null) throw new IllegalStateException("provider down");
                return ChatResponse.builder().aiMessage(AiMessage.from(reply)).build();
            }
        };
        var llm = new OpenRouterService(fake);
        return new Graph(
                new IdentifyIntentNode(llm, new IdentifyIntent(new ProfessionalRepository())),
                new SchedulerNode(appointments),
                new CancellerNode(appointments),
                new MessageGeneratorNode(llm, new MessageGenerator()));
    }

    @Test
    void scheduleIntentBooksTheAppointmentAndReplies() {
        Graph graph = graph(
                "{\"intent\":\"schedule\",\"professionalId\":3,\"professionalName\":\"Dr. Carlos Eduardo\","
                        + "\"datetime\":\"2030-05-20T16:00:00.000Z\",\"patientName\":\"Maria\",\"reason\":\"dor no joelho\"}",
                "{\"message\":\"Consulta confirmada!\"}");

        GraphState result = graph.invoke("Quero marcar com o Dr. Carlos amanhã às 16h, sou a Maria");

        assertTrue(result.actionSuccess());
        assertFalse(appointments.checkAvailability(3, slot));
        assertEquals("Consulta confirmada!", result.lastMessageText());
        assertEquals(2, result.messages().size()); // user question + generated reply
        assertTrue(userPrompts.get(1).contains("schedule_success"));
    }

    @Test
    void cancelIntentRemovesTheAppointment() {
        appointments.bookAppointment(3, slot, "Maria", "x");
        Graph graph = graph(
                "{\"intent\":\"cancel\",\"professionalId\":3,\"datetime\":\"2030-05-20T16:00:00.000Z\",\"patientName\":\"Maria\"}",
                "{\"message\":\"Cancelada.\"}");

        GraphState result = graph.invoke("Cancele minha consulta");

        assertTrue(result.actionSuccess());
        assertTrue(appointments.checkAvailability(3, slot));
        assertTrue(userPrompts.get(1).contains("cancel_success"));
    }

    @Test
    void failedActionStillProducesAReply() {
        Graph graph = graph(
                "{\"intent\":\"cancel\",\"professionalId\":3,\"datetime\":\"2030-05-20T16:00:00.000Z\",\"patientName\":\"Maria\"}",
                "{\"message\":\"Não encontrei a consulta.\"}");

        GraphState result = graph.invoke("Cancele minha consulta");

        assertFalse(result.actionSuccess());
        assertEquals("Não encontrei a consulta.", result.lastMessageText());
        assertTrue(userPrompts.get(1).contains("cancel_error"));
    }

    @Test
    void unknownIntentSkipsStraightToTheMessage() {
        Graph graph = graph("{\"intent\":\"unknown\"}", "{\"message\":\"Só ajudo com consultas.\"}");

        GraphState result = graph.invoke("Qual o clima hoje?");

        assertNull(result.actionSuccess());
        assertEquals("Só ajudo com consultas.", result.lastMessageText());
        assertTrue(userPrompts.get(1).contains("unknown_error"));
    }

    @Test
    void intentFailureGoesToTheMessageNode() {
        Graph graph = graph(null, "{\"message\":\"Desculpe.\"}");

        GraphState result = graph.invoke("Quero marcar uma consulta");

        assertNotNull(result.error());
        assertEquals("Desculpe.", result.lastMessageText());
    }
}
