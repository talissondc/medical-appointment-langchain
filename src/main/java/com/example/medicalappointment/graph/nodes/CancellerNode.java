package com.example.medicalappointment.graph.nodes;

import com.example.medicalappointment.graph.GraphState;
import com.example.medicalappointment.services.AppointmentService;
import com.example.medicalappointment.util.DateTimeParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.UnaryOperator;

@Slf4j
@Component
@RequiredArgsConstructor
public class CancellerNode implements UnaryOperator<GraphState> {

    private final AppointmentService appointmentService;

    @Override
    public GraphState apply(GraphState state) {
        try {
            log.info("❌ Cancelling appointment...");

            List<String> errors = RequiredAppointmentFields.missing(state);
            if (!errors.isEmpty()) {
                String errorMessages = String.join(", ", errors);
                log.warn("⚠️  Validation failed: {}", errorMessages);
                return state.toBuilder()
                        .actionSuccess(false)
                        .actionError(errorMessages)
                        .build();
            }

            appointmentService.cancelAppointment(
                    state.professionalId(),
                    state.patientName(),
                    DateTimeParser.parse(state.datetime())
            );

            return state.toBuilder().actionSuccess(true).build();
        } catch (Exception e) {
            log.warn("❌ Cancellation failed: {}", e.getMessage());
            return state.toBuilder()
                    .actionSuccess(false)
                    .actionError(e.getMessage() != null ? e.getMessage() : "Cancellation failed")
                    .build();
        }
    }
}
