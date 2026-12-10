package com.example.medicalappointment.graph.nodes;

import com.example.medicalappointment.graph.GraphState;
import com.example.medicalappointment.repository.AppointmentRepository;
import com.example.medicalappointment.services.AppointmentService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CancellerNodeTest {

    private final AppointmentService service = new AppointmentService(new AppointmentRepository());
    private final CancellerNode node = new CancellerNode(service);
    private final LocalDateTime slot = LocalDateTime.of(2030, 5, 20, 11, 0);

    @Test
    void cancelsExistingAppointment() {
        service.bookAppointment(1, slot, "Maria", "check-up");

        GraphState result = node.apply(GraphState.builder()
                .professionalId(1L).patientName("Maria").datetime("2030-05-20T11:00:00.000Z").build());

        assertTrue(result.actionSuccess());
        assertTrue(service.checkAvailability(1, slot));
    }

    @Test
    void reportsAllMissingFields() {
        GraphState result = node.apply(GraphState.builder().build());

        assertFalse(result.actionSuccess());
        assertEquals("Professional ID is required, Appointment datetime is required, Patient name is required",
                result.actionError());
    }

    @Test
    void reportsAppointmentNotFound() {
        GraphState result = node.apply(GraphState.builder()
                .professionalId(1L).patientName("Maria").datetime("2030-05-20T11:00:00.000Z").build());

        assertFalse(result.actionSuccess());
        assertEquals("Agendamento não encontrado para cancelamento", result.actionError());
    }

    @Test
    void reportsInvalidDatetime() {
        GraphState result = node.apply(GraphState.builder()
                .professionalId(1L).patientName("Maria").datetime("amanhã").build());

        assertFalse(result.actionSuccess());
        assertTrue(result.actionError().contains("Invalid appointment datetime"));
    }

    @Test
    void keepsOtherStateFields() {
        GraphState result = node.apply(GraphState.builder().reason("check-up").build());
        assertEquals("check-up", result.reason());
    }
}
