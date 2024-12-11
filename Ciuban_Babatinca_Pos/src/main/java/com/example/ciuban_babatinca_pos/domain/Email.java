package com.example.ciuban_babatinca_pos.domain;

import java.util.Objects;
import java.util.regex.Pattern;

public record Email(String value) {


    public Email {
        if (value == null) throw EmailException.fornullValue();
        if (!isValidEmail(value)) throw EmailException.forInvalidFormat();
    }

    public static class EmailException extends RuntimeException {
        private EmailException(String message) {
            super(message);
        }

        static EmailException fornullValue() {
            return new EmailException("Email darf nicht null sein");
        }

        static EmailException forInvalidFormat() {
            return new EmailException("Ungültiges Email-Format");
        }
    }

    private boolean isValidEmail(String email) {
        String regex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(regex);
    }
}
