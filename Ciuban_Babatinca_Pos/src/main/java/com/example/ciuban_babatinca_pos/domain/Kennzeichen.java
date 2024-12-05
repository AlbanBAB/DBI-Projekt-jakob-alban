package com.example.ciuban_babatinca_pos.domain;

import java.util.Objects;

public record Kennzeichen (String value){

    public Kennzeichen{
        if(value == null) throw KennzeichenException.fornullValue();
        if(value.length() >= 8) throw KennzeichenException.forManyChar();
    }

  public  static class KennzeichenException extends RuntimeException {
        private KennzeichenException(String message) {
            super(message);
        }
        static KennzeichenException fornullValue(){
            return new KennzeichenException("Value darf nicht null sein");
        }

        static KennzeichenException forManyChar(){
            return new KennzeichenException("Kennzeichen kann maximal 8 Zeichen haben");
        }
    }
}
