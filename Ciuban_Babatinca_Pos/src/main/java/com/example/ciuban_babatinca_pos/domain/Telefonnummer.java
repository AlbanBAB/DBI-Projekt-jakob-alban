package com.example.ciuban_babatinca_pos.domain;


import java.util.Objects;

public record Telefonnummer(String value) {

    public Telefonnummer{
        if (value == null) throw TelefonnummerException.fornullValue();
        if (!isValidPhoneNumber(value)) throw TelefonnummerException.forInvalidFormat();
    }

    public static class TelefonnummerException extends RuntimeException {
        private TelefonnummerException(String message) {super(message);}

        static TelefonnummerException fornullValue() {return new TelefonnummerException("Telefonnummer darf nicht null sein");}
        static TelefonnummerException forInvalidFormat() {return new TelefonnummerException("Telefonnummer entspricht nicht dem erwarteten Format");}
    }

    private boolean isValidPhoneNumber(String phoneNumber) {
        String regex = "^\\+?[1-9]\\d{1,14}$";
        return phoneNumber.matches(regex);
    }

}
