package com.example.ciuban_babatinca_pos.persistence.Converter;

import com.example.ciuban_babatinca_pos.domain.Kennzeichen;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Objects;
import java.util.Optional;

@Converter(autoApply = true)
public class KennzeichenConverter implements AttributeConverter <Kennzeichen, String>
{

    @Override
    public String convertToDatabaseColumn(Kennzeichen kennzeichen) {
        return Optional.ofNullable(kennzeichen)
                .map(Kennzeichen::value)
                .filter(Objects::nonNull)
                .orElse(null);
    }

    @Override
    public Kennzeichen convertToEntityAttribute(String dbData) {
        return switch (dbData){
            case null -> null;
            default -> new Kennzeichen(dbData);
        };
    }
}
