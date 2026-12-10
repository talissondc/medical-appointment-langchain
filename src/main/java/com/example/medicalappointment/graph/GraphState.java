package com.example.medicalappointment.graph;

import com.example.medicalappointment.model.Appointment;
import com.example.medicalappointment.model.Intent;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import lombok.Builder;

import java.util.ArrayList;
import java.util.List;

/**
 * State passed between graph nodes (AppointmentStateAnnotation in the TS version).
 * Immutable: a node returns a modified copy (state.toBuilder()...build()) instead of a
 * "Partial<GraphState>". Fields a node does not set keep their value.
 */
@Builder(toBuilder = true)
public record GraphState(
        List<ChatMessage> messages,
        String patientName,
        Intent intent,
        Long professionalId,
        String professionalName,
        String datetime,
        String reason,
        Boolean actionSuccess,
        String actionError,
        Appointment appointmentData,
        String error
) {

    /** Text of the last message (TS: state.messages.at(-1).text), or null when there are no messages. */
    public String lastMessageText() {
        if (messages == null || messages.isEmpty()) {
            return null;
        }
        ChatMessage last = messages.getLast();
        return switch (last) {
            case UserMessage user -> user.hasSingleText() ? user.singleText() : user.toString();
            case AiMessage ai -> ai.text();
            case SystemMessage system -> system.text();
            default -> last.toString();
        };
    }

    /** Copy of this state with the message appended (TS: messages: [...state.messages, new AIMessage(...)]). */
    public GraphState withMessage(ChatMessage message) {
        List<ChatMessage> updated = new ArrayList<>(messages != null ? messages : List.of());
        updated.add(message);
        return toBuilder().messages(List.copyOf(updated)).build();
    }
}
