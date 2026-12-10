package com.example.medicalappointment.controller;

import com.example.medicalappointment.graph.Graph;
import com.example.medicalappointment.graph.GraphState;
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
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChatControllerTest {

    private Graph realGraphWithFakeLlm() {
        ChatModel fake = new ChatModel() {
            @Override
            public ChatResponse doChat(ChatRequest request) {
                String system = ((SystemMessage) request.messages().get(0)).text();
                String reply = system.contains("Intent Classifier")
                        ? "{\"intent\":\"schedule\",\"professionalId\":3,\"datetime\":\"2030-05-20T16:00:00.000Z\",\"patientName\":\"Maria\"}"
                        : "{\"message\":\"Consulta confirmada!\"}";
                return ChatResponse.builder().aiMessage(AiMessage.from(reply)).build();
            }
        };
        var llm = new OpenRouterService(fake);
        var appointments = new AppointmentService(new AppointmentRepository());
        return new Graph(
                new IdentifyIntentNode(llm, new IdentifyIntent(new ProfessionalRepository())),
                new SchedulerNode(appointments),
                new CancellerNode(appointments),
                new MessageGeneratorNode(llm, new MessageGenerator()));
    }

    private MockMvc mvc(Graph graph) {
        return MockMvcBuilders.standaloneSetup(new ChatController(graph)).build();
    }

    @Test
    void answersWithTheGeneratedMessage() throws Exception {
        mvc(realGraphWithFakeLlm())
                .perform(post("/chat").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"Quero marcar com o Dr. Carlos às 16h\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Consulta confirmada!"))
                .andExpect(jsonPath("$.intent").value("schedule"))
                .andExpect(jsonPath("$.actionSuccess").value(true))
                .andExpect(jsonPath("$.appointmentData.patientName").value("Maria"));
    }

    @Test
    void rejectsQuestionShorterThan10Characters() throws Exception {
        mvc(realGraphWithFakeLlm())
                .perform(post("/chat").contentType(MediaType.APPLICATION_JSON).content("{\"question\":\"oi\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMissingQuestion() throws Exception {
        mvc(realGraphWithFakeLlm())
                .perform(post("/chat").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returns500WhenTheGraphThrows() throws Exception {
        Graph failing = new Graph(null, null, null, null) {
            @Override
            public GraphState invoke(String question) {
                throw new IllegalStateException("boom");
            }
        };

        mvc(failing)
                .perform(post("/chat").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"uma pergunta qualquer\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("An error occurred while processing your request."));
    }
}
