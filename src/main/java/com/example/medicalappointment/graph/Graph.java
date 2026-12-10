package com.example.medicalappointment.graph;

import com.example.medicalappointment.graph.nodes.CancellerNode;
import com.example.medicalappointment.graph.nodes.IdentifyIntentNode;
import com.example.medicalappointment.graph.nodes.MessageGeneratorNode;
import com.example.medicalappointment.graph.nodes.SchedulerNode;
import com.example.medicalappointment.model.Intent;
import dev.langchain4j.data.message.UserMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class Graph {

    private enum Route { SCHEDULE, CANCEL, MESSAGE }

    private final IdentifyIntentNode identifyIntent;
    private final SchedulerNode scheduler;
    private final CancellerNode canceller;
    private final MessageGeneratorNode messageGenerator;

    public GraphState invoke(String question) {
        return invoke(GraphState.builder().messages(List.of(UserMessage.from(question))).build());
    }

    public GraphState invoke(GraphState initialState) {
        GraphState state = identifyIntent.apply(initialState);

        state = switch (route(state)) {
            case SCHEDULE -> scheduler.apply(state);
            case CANCEL -> canceller.apply(state);
            case MESSAGE -> state;
        };

        return messageGenerator.apply(state);
    }

    private Route route(GraphState state) {
        if (state.error() != null || state.intent() == null || state.intent() == Intent.unknown) {
            return Route.MESSAGE;
        }
        log.info("➡️  Routing based on intent: {}", state.intent());
        return state.intent() == Intent.schedule ? Route.SCHEDULE : Route.CANCEL;
    }
}
