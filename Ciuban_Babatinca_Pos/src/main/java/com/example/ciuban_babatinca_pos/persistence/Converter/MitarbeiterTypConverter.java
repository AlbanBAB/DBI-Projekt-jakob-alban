package com.example.ciuban_babatinca_pos.persistence.Converter;

import com.example.ciuban_babatinca_pos.domain.Karosserie;
import com.example.ciuban_babatinca_pos.domain.Kennzeichen;
import com.example.ciuban_babatinca_pos.domain.MitarbeiterTyp;
import com.example.ciuban_babatinca_pos.persistence.exceptions.DataQualityException;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MitarbeiterTypConverter implements AttributeConverter<MitarbeiterTyp, Character> {


    static final String valid_values = "'W','A','P','S','M'";
    public static final String COLUMN_DEFINITION = "enum("+valid_values+")";
    @Override
    public Character convertToDatabaseColumn(MitarbeiterTyp mitarbeiterTyp) {

        return switch (mitarbeiterTyp){
            case WERKSTATTMECHANIKER -> 'W';
            case AUFSICHT -> 'A';
            case VERKAUEFER -> 'V';
            case PUTZKRAFT -> 'P';
            case SERVICE -> 'S';
            case MANAGER -> 'M';
            case null -> null;
        };
    }

    @Override
    public MitarbeiterTyp convertToEntityAttribute(Character dbdata) {
        return switch (dbdata){
            case 'W' -> MitarbeiterTyp.WERKSTATTMECHANIKER;
            case 'A' -> MitarbeiterTyp.AUFSICHT;
            case 'V' -> MitarbeiterTyp.VERKAUEFER;
            case 'P' -> MitarbeiterTyp.PUTZKRAFT;
            case 'S' -> MitarbeiterTyp.SERVICE;
            case 'M' -> MitarbeiterTyp.MANAGER;
            case null -> null;
            default -> throw DataQualityException.forUnsupportedEnumLiteral(dbdata, MitarbeiterTyp.class, valid_values);
        };
    }
}
