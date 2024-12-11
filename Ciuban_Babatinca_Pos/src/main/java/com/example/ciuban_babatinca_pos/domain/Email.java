package com.example.ciuban_babatinca_pos.domain;

import java.util.Objects;
import java.util.regex.Pattern;

public record Email(String value) {


    public Email {
        if (value == null) throw EmailException.fornullValue();
    }

    public static class EmailException extends RuntimeException {
        private EmailException(String message) {
            super(message);
        }

        static EmailException fornullValue() {
            return new EmailException("Value darf nicht null sein");
        }

        static EmailException forInvalidFormat() {
            return new EmailException("Ungültiges Email-Format");
        }
    }
}
