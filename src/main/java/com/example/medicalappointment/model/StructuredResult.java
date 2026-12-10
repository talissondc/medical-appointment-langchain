package com.example.medicalappointment.model;

public record StructuredResult<T>(boolean success, T data, String error) {

    public static <T> StructuredResult<T> ok(T data) {
        return new StructuredResult<>(true, data, null);
    }

    public static <T> StructuredResult<T> failure(String error) {
        return new StructuredResult<>(false, null, error);
    }
}
