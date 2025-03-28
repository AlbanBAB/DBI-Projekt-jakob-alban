package com.example.ciuban_babatinca_pos.domain;

import com.example.ciuban_babatinca_pos.persistence.Converter.GetriebeConverter;
import com.example.ciuban_babatinca_pos.persistence.Converter.KarosserieConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;
import org.springframework.boot.Banner;

@Embeddable
public record Modell(String marke, String modell, int leistung, int sitze, @Convert(converter= KarosserieConverter.class) Karosserie karosserie, @Convert(converter = GetriebeConverter.class) Getriebe getriebe) {
    public Modell {
        if (marke == null || modell == null || karosserie == null || getriebe == null) {
            throw ModellException.forNullValues();
        }
        if(!marke.matches("[a-zA-Z]*")){
            throw ModellException.forInvalidCharsMarke();
        }
        if(!modell.matches("[a-zA-Z0-9]*")){
            throw ModellException.forInvalidCharsModell();
        }
        if(leistung < 5){
            throw ModellException.forInvalidLeistung();
        }
        if(sitze < 1 || sitze > 7){
            throw ModellException.forInvalidSitze();
        }
    }

    public static class ModellException extends RuntimeException {
        private ModellException(String message) {super(message);}

        static ModellException forNullValues(){return new ModellException("Kein Wert darf null betragen");}
        static ModellException forInvalidCharsMarke(){return new ModellException("Marke darf nur Buchstaben beinhalten");}
        static ModellException forInvalidCharsModell(){return new ModellException("Modell darf keine Sonderzeichen beinhalten");}
        static ModellException forInvalidLeistung(){return new ModellException("Leistung muss mindestens 5PS betragen");}
        static ModellException forInvalidSitze(){return new ModellException("Es gibt min 1 und max 7 Sitze");}
    }
}
