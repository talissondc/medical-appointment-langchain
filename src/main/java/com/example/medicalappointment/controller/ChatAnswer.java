package com.example.medicalappointment.controller;

import com.example.medicalappointment.graph.GraphState;
import com.example.medicalappointment.model.Appointment;
import com.example.medicalappointment.model.Intent;

public record ChatAnswer(
        String message,
        Intent intent,
        Boolean actionSuccess,
        String actionError,
        Appointment appointmentData,
        String error
) {

    public static ChatAnswer from(GraphState state) {
        return new ChatAnswer(
                state.lastMessageText(),
                state.intent(),
                state.actionSuccess(),
                state.actionError(),
                state.appointmentData(),
                state.error()
        );
    }
}
