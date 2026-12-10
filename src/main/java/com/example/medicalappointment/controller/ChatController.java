package com.example.medicalappointment.controller;

import com.example.medicalappointment.graph.Graph;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
public class ChatController {

    private final Graph graph;

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@Valid @RequestBody ChatQuestion body) {
        try {
            return ResponseEntity.ok(ChatAnswer.from(graph.invoke(body.question())));
        } catch (Exception e) {
            log.error("❌ Error processing request", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "An error occurred while processing your request."));
        }
    }
}
