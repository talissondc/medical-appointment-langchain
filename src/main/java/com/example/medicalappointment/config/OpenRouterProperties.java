package com.example.medicalappointment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "openrouter")
public record OpenRouterProperties(
        String apiKey,
        String httpReferer,
        String xTitle,
        Provider provider,
        List<String> models,
        Double temperature
) {
    public record Provider(Sort sort) {
        public record Sort(
                String by,
                String partition
        ){}
    }
}
