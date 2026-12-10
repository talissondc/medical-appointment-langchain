package com.example.medicalappointment.services;

import com.example.medicalappointment.model.Appointment;
import com.example.medicalappointment.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public Optional<Appointment> findAppointment(long professionalId, LocalDateTime date) {
        return appointmentRepository.findByProfessionalIdAndDate(professionalId, date);
    }

    public Optional<Appointment> findAppointment(long professionalId, LocalDateTime date, String patientName) {
        return findAppointment(professionalId, date)
                .filter(appointment -> appointment.patientName().equals(patientName));
    }

    public boolean checkAvailability(long professionalId, LocalDateTime date) {
        return findAppointment(professionalId, date).isEmpty();
    }

    public synchronized Appointment bookAppointment(long professionalId, LocalDateTime date, String patientName, String reason) {
        if (!checkAvailability(professionalId, date)) {
            throw new IllegalStateException("Horário indisponível para este profissional");
        }
        return appointmentRepository.save(new Appointment(date, patientName, reason, professionalId));
    }

    public synchronized void cancelAppointment(long professionalId, String patientName, LocalDateTime date) {
        Appointment appointment = findAppointment(professionalId, date, patientName)
                .orElseThrow(() -> new NoSuchElementException("Agendamento não encontrado para cancelamento"));
        appointmentRepository.delete(appointment);
    }
}
