package com.example.medicalappointment.graph.nodes;

import com.example.medicalappointment.graph.GraphState;
import com.example.medicalappointment.model.Appointment;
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
public class SchedulerNode implements UnaryOperator<GraphState> {

    private static final String DEFAULT_REASON = "general consultation";

    private final AppointmentService appointmentService;

    @Override
    public GraphState apply(GraphState state) {
        log.info("📅 Scheduling appointment...");

        try {
            List<String> errors = RequiredAppointmentFields.missing(state);
            if (!errors.isEmpty()) {
                String errorMessages = String.join(", ", errors);
                log.warn("⚠️  Validation failed: {}", errorMessages);
                return state.toBuilder()
                        .actionSuccess(false)
                        .actionError(errorMessages)
                        .build();
            }

            Appointment appointment = appointmentService.bookAppointment(
                    state.professionalId(),
                    DateTimeParser.parse(state.datetime()),
                    state.patientName(),
                    state.reason() != null ? state.reason() : DEFAULT_REASON
            );

            log.info("✅ Appointment scheduled successfully");

            return state.toBuilder()
                    .actionSuccess(true)
                    .appointmentData(appointment)
                    .build();
        } catch (Exception e) {
            log.warn("❌ Scheduling failed: {}", e.getMessage());
            return state.toBuilder()
                    .actionSuccess(false)
                    .actionError(e.getMessage() != null ? e.getMessage() : "Scheduling failed")
                    .build();
        }
    }
}
