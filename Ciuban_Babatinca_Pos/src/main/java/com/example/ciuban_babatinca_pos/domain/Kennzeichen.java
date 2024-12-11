package com.example.ciuban_babatinca_pos.domain;

import java.util.Objects;

public record Kennzeichen (String value){

    public Kennzeichen{
        if(value == null) throw KennzeichenException.fornullValue();
        if(value.length() > 8) throw KennzeichenException.forManyChar();
        if(value.length() < 3) throw KennzeichenException.forFewChar();
        value = value.toUpperCase();
        if (!value.matches("[A-Z0-9\\-]*")) {
            throw KennzeichenException.forInvalidCharacters();
        }
    }

  public  static class KennzeichenException extends RuntimeException {
        private KennzeichenException(String message) {
            super(message);
        }

        static KennzeichenException fornullValue(){
            return new KennzeichenException("Value darf nicht null sein");
        }

        static KennzeichenException forManyChar(){
            return new KennzeichenException("Kennzeichen darf max 8 Zeichen haben");
        }

        static KennzeichenException forFewChar(){
            return new KennzeichenException("Kennzeichen muss min 3 Zeichen haben");
        }

        static KennzeichenException forInvalidCharacters(){
            return new KennzeichenException("Kennzeichen dürfen keine Sonderzeichen beinhaltet");
        }
    }
}
