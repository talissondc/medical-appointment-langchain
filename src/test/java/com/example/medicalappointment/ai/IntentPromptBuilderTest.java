package com.example.medicalappointment.ai;

import com.example.medicalappointment.model.IntentData;
import com.example.medicalappointment.prompts.IdentifyIntent;
import com.example.medicalappointment.repository.ProfessionalRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.service.output.JsonSchemas;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IntentPromptBuilderTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final IdentifyIntent builder = new IdentifyIntent(new ProfessionalRepository());

    @Test
    void systemPromptIsValidJsonWithProfessionalsAndDate() throws Exception {
        String prompt = builder.systemPrompt();
        JsonNode json = mapper.readTree(prompt);
        assertEquals(3, json.get("professionals").size());
        assertEquals("Dr. Alicio da Silva", json.get("professionals").get(0).get("name").asText());
        assertTrue(json.get("current_date").asText().endsWith("Z"));
        // langchain4j treats {{x}} as a template variable, so the prompt must not contain it.
        assertFalse(prompt.contains("{{"));
        assertFalse(prompt.contains("}}"));
    }

    @Test
    void examplesShowPatientNameAndUseCurrentDates() throws Exception {
        JsonNode examples = mapper.readTree(builder.systemPrompt()).get("examples");
        String today = java.time.LocalDate.now(java.time.ZoneOffset.UTC).toString();
        String tomorrow = java.time.LocalDate.now(java.time.ZoneOffset.UTC).plusDays(1).toString();

        for (JsonNode example : examples) {
            JsonNode output = example.get("output");
            if (!"unknown".equals(output.get("intent").asText())) {
                assertTrue(output.has("patientName"), example.toString());
                String datetime = output.get("datetime").asText();
                assertTrue(datetime.startsWith(today) || datetime.startsWith(tomorrow), datetime);
            }
        }
        assertFalse(builder.systemPrompt().contains("__"));
    }

    @Test
    void userPromptEscapesQuotesInTheQuestion() throws Exception {
        JsonNode json = mapper.readTree(builder.userPrompt("Cancel \"my\" appointment"));
        assertEquals("Cancel \"my\" appointment", json.get("question").asText());
        assertEquals(5, json.get("instructions").size());
    }

    @Test
    void intentDataProducesJsonSchemaWithDescriptions() {
        var schema = JsonSchemas.jsonSchemaFrom(IntentData.class).orElseThrow();
        String text = schema.toString();
        assertTrue(text.contains("The user intent"), text);
        assertTrue(text.contains("professionalId"), text);
    }
}
