package com.example.medicalappointment.repository;

import com.example.medicalappointment.model.Appointment;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class AppointmentRepository {
    private final List<Appointment> data = new CopyOnWriteArrayList<>(List.of(
            new Appointment(LocalDateTime.now().plusHours(3).truncatedTo(ChronoUnit.MINUTES),
                    "Joao da Silva", "check-up regular", 1),
            new Appointment(LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.MINUTES),
                    "Ana Costa", "Erupção cutânea", 2)
    ));

    public Optional<Appointment> findByProfessionalIdAndDate(long professionalId, LocalDateTime date) {
        return data.stream()
                .filter(appointment -> appointment.professionalId() == professionalId
                        && appointment.date().equals(date))
                .findFirst();
    }

    public Appointment save(Appointment appointment) {
        data.add(appointment);
        return appointment;
    }

    public void delete(Appointment appointment) {
        data.remove(appointment);
    }
}
