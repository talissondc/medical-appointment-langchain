package com.example.medicalappointment.services;

import com.example.medicalappointment.repository.AppointmentRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentServiceTest {

    private final AppointmentService service = new AppointmentService(new AppointmentRepository());
    private final LocalDateTime slot = LocalDateTime.now().plusDays(5).withNano(0);

    @Test
    void bookedSlotBecomesUnavailable() {
        assertTrue(service.checkAvailability(3, slot));
        service.bookAppointment(3, slot, "Maria", "dor no joelho");
        assertFalse(service.checkAvailability(3, slot));
    }

    @Test
    void bookingTakenSlotFails() {
        service.bookAppointment(3, slot, "Maria", "dor no joelho");
        assertThrows(IllegalStateException.class, () -> service.bookAppointment(3, slot, "Outro", "x"));
    }

    @Test
    void cancelFreesSlot() {
        service.bookAppointment(3, slot, "Maria", "dor no joelho");
        service.cancelAppointment(3, "Maria", slot);
        assertTrue(service.checkAvailability(3, slot));
    }

    @Test
    void cancelWithWrongPatientFails() {
        service.bookAppointment(3, slot, "Maria", "dor no joelho");
        assertThrows(NoSuchElementException.class, () -> service.cancelAppointment(3, "Outra", slot));
    }
}
