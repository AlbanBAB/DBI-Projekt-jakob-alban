package com.example.ciuban_babatinca_pos.persistence.Converter;
import com.example.ciuban_babatinca_pos.domain.Getriebe;
import com.example.ciuban_babatinca_pos.domain.Karosserie;
import com.example.ciuban_babatinca_pos.domain.Kennzeichen;
import com.example.ciuban_babatinca_pos.persistence.exceptions.DataQualityException;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Objects;
import java.util.Optional;

import static com.example.ciuban_babatinca_pos.domain.MitarbeiterTyp.AUFSICHT;

@Converter(autoApply = true)

public class KarosserieConverter implements AttributeConverter <Karosserie, Character> {


    static final String valid_values = "'L','C','A','K','S','O'";
    public static final String COLUMN_DEFINITION = "enum("+valid_values+")";

    @Override
    public Character convertToDatabaseColumn(Karosserie karosserie) {
        return switch (karosserie){
            case LIMOUSINE -> 'L';
            case COUPE -> 'C';
            case CABRIO -> 'A';
            case KOMPAKT -> 'K';
            case SUV -> 'S';
            case SONSTIGE -> 'O';
            case null -> null;
        };
    }

    @Override
    public Karosserie convertToEntityAttribute(Character c) {
        return switch (c){
            case 'L' -> Karosserie.LIMOUSINE;
            case 'C' -> Karosserie.COUPE;
            case 'A' -> Karosserie.CABRIO;
            case 'K' -> Karosserie.KOMPAKT;
            case 'S' -> Karosserie.SUV;
            case 'O' -> Karosserie.SONSTIGE;
            case null -> null;
            default -> throw DataQualityException.forUnsupportedEnumLiteral(c, Karosserie.class, valid_values);
        };
    }
}
