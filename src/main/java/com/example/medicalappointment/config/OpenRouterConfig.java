package com.example.medicalappointment.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiChatRequestParameters;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class OpenRouterConfig {

    @Bean
    public ChatModel openRouterChatModel(OpenRouterProperties properties) {
        var provider = properties.provider();

        var customParameters = Map.<String, Object>of(
                "models", properties.models(),
                "provider", Map.of(
                        "sort", Map.of(
                                "by", provider.sort().by(),
                                "partition", provider.sort().partition()
                        )
                )
        );

        var requestParameters = OpenAiChatRequestParameters.builder()
                .customParameters(customParameters).build();

        return OpenAiChatModel.builder().apiKey(properties.apiKey())
                .baseUrl("https://openrouter.ai/api/v1")
                .modelName(properties.models().getFirst())
                .temperature(properties.temperature())
                .customHeaders(Map.of(
                        "Http-Referer", properties.httpReferer(),
                        "X-Title", properties.xTitle()
                ))
                .defaultRequestParameters(requestParameters)
                .build();
    }
}
