package com.example.ciuban_babatinca_pos.persistence.Converter;
import com.example.ciuban_babatinca_pos.domain.Getriebe;
import com.example.ciuban_babatinca_pos.persistence.exceptions.DataQualityException;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Objects;
import java.util.Optional;

@Converter(autoApply = true)
public class GetriebeConverter implements AttributeConverter<Getriebe, Character> {

     static final String valid_values = "'M','A'";
     public static final String COLUMN_DEFINITION = "enum ("+valid_values+")";
    @Override
    public Character convertToDatabaseColumn(Getriebe getriebe) {
        return switch (getriebe){
            case MANUELL -> 'M';
            case AUTOMATIK -> 'A';
            case null -> null;

        };
    }

    @Override
    public Getriebe convertToEntityAttribute(Character character) {
        return switch (character){
            case 'M' -> Getriebe.MANUELL;
            case 'A' -> Getriebe.AUTOMATIK;
            case null -> null;
            default -> throw DataQualityException.forUnsupportedEnumLiteral(character, Getriebe.class, valid_values);
        };
    }
}
