package com.example.medicalappointment.util;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

public final class DateTimeParser {

    private DateTimeParser() {
    }

    /**
     * Parses the ISO string produced by the LLM (e.g. 2026-02-12T16:00:00.000Z) into a LocalDateTime.
     * The offset is dropped, so the wall-clock time is kept (16:00Z -> 16:00). A string without
     * an offset (2026-02-12T16:00:00) is also accepted.
     */
    public static LocalDateTime parse(String value) {
        try {
            return OffsetDateTime.parse(value).toLocalDateTime();
        } catch (DateTimeParseException withOffsetFailed) {
            try {
                return LocalDateTime.parse(value);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid appointment datetime: " + value, e);
            }
        }
    }
}
