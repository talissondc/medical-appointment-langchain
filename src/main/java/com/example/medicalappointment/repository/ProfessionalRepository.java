package com.example.medicalappointment.repository;

import com.example.medicalappointment.model.Professional;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProfessionalRepository {

    private final List<Professional> data = List.of(
            new Professional(1, "Dr. Alicio da Silva", "Cardiologia"),
            new Professional(2, "Dra. Beatriz Mendes", "Dermatologia"),
            new Professional(3, "Dr. Carlos Eduardo", "Ortopedia")
    );

    public List<Professional> findAll() {
        return data;
    }

    public Optional<Professional> findById(long id) {
        return data.stream().filter(professional -> professional.id() == id).findFirst();
    }
}
