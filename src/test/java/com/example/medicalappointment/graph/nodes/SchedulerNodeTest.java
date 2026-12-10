package com.example.medicalappointment.graph.nodes;

import com.example.medicalappointment.graph.GraphState;
import com.example.medicalappointment.repository.AppointmentRepository;
import com.example.medicalappointment.services.AppointmentService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class SchedulerNodeTest {

    private final AppointmentService service = new AppointmentService(new AppointmentRepository());
    private final SchedulerNode node = new SchedulerNode(service);
    private final LocalDateTime slot = LocalDateTime.of(2030, 5, 20, 16, 0);

    private GraphState.GraphStateBuilder request() {
        return GraphState.builder().professionalId(3L).patientName("Maria").datetime("2030-05-20T16:00:00.000Z");
    }

    @Test
    void booksTheAppointmentAndStoresItInTheState() {
        GraphState result = node.apply(request().reason("dor no joelho").build());

        assertTrue(result.actionSuccess());
        assertEquals("dor no joelho", result.appointmentData().reason());
        assertEquals(slot, result.appointmentData().date());
        assertFalse(service.checkAvailability(3, slot));
    }

    @Test
    void usesGeneralConsultationWhenThereIsNoReason() {
        GraphState result = node.apply(request().build());

        assertEquals("general consultation", result.appointmentData().reason());
    }

    @Test
    void reportsAllMissingFields() {
        GraphState result = node.apply(GraphState.builder().build());

        assertFalse(result.actionSuccess());
        assertEquals("Professional ID is required, Appointment datetime is required, Patient name is required",
                result.actionError());
        assertNull(result.appointmentData());
    }

    @Test
    void reportsUnavailableSlotWhenBookedTwice() {
        node.apply(request().build());

        GraphState second = node.apply(request().patientName("Outra").build());

        assertFalse(second.actionSuccess());
        assertEquals("Horário indisponível para este profissional", second.actionError());
    }

    @Test
    void keepsOtherStateFields() {
        GraphState result = node.apply(request().professionalName("Dr. X").build());
        assertEquals("Dr. X", result.professionalName());
    }
}
