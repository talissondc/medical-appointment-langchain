package com.example.medicalappointment.graph.nodes;

import com.example.medicalappointment.graph.GraphState;

import java.util.ArrayList;
import java.util.List;

final class RequiredAppointmentFields {

    private RequiredAppointmentFields() {
    }

    static List<String> missing(GraphState state) {
        List<String> errors = new ArrayList<>();
        if (state.professionalId() == null) errors.add("Professional ID is required");
        if (state.datetime() == null) errors.add("Appointment datetime is required");
        if (state.patientName() == null) errors.add("Patient name is required");
        return errors;
    }
}
