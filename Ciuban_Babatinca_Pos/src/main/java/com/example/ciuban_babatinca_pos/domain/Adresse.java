package com.example.ciuban_babatinca_pos.domain;

import jakarta.persistence.Embeddable;
import lombok.Getter;

@Embeddable
public record Adresse(String ort, String plz, String strasse, String hausnr) {

    public Adresse {
        if (ort == null || plz == null || strasse == null || hausnr == null) {
            throw AdresseException.forNullValues();
        }
        if (!ort.matches("[a-zA-Z]*")) {
            throw AdresseException.forInvalidCharactersOrt();
        }
        if (!plz.matches("^[a-zA-Z0-9]+$")) {
            throw AdresseException.forInvalidCharactersPlz();
        }
        if (!strasse.matches("[a-zA-Z]*")) {
            throw AdresseException.forInvalidCharactersStrasse();
        }
        if (!hausnr.matches("^[a-zA-Z0-9]+$")) {
            throw AdresseException.forInvalidCharactersHausnr();
        }
    }


    public static class AdresseException extends RuntimeException {
        private AdresseException(String message) {
            super(message);
        }

        static AdresseException forNullValues(){
            return new AdresseException("Kein Wert darf null betragen");
        }

        static AdresseException forInvalidCharactersOrt(){
            return new AdresseException("Ort darf keine Sonderzeichen beinhalten");
        }

        static AdresseException forInvalidCharactersPlz(){
            return new AdresseException("Plz darf keine Sonderzeichen beinhalten");
        }

        static AdresseException forInvalidCharactersStrasse(){
            return new AdresseException("Strasse darf keine Sonderzeichen beinhalten");

        }

        static AdresseException forInvalidCharactersHausnr(){
            return new AdresseException("Hausnr darf keine Sonderzeichen beinhalten");

        }

    }
}
