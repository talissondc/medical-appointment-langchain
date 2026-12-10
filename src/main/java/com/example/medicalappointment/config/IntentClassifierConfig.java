package com.example.medicalappointment.config;

import com.example.medicalappointment.prompts.IntentClassifier;
import com.example.medicalappointment.prompts.IdentifyIntent;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IntentClassifierConfig {

    @Bean
    public IntentClassifier intentClassifier(ChatModel chatModel, IdentifyIntent prompts) {
        return AiServices.builder(IntentClassifier.class)
                .chatModel(chatModel)
                .systemMessageProvider(memoryId -> prompts.systemPrompt())
                .build();
    }
}
