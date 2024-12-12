package com.example.ciuban_babatinca_pos.persistence.Converter;

import com.example.ciuban_babatinca_pos.domain.Kennzeichen;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Objects;
import java.util.Optional;

@Converter(autoApply = true)
public class TelefonnummerConverter implements AttributeConverter<Telefonnummer, String> {

    @Override
    public String convertToDatabaseColumn(Telefonnummer telefonnummer) {
        return Optional.ofNullable(telefonnummer)
                .map(Telefonnummer::value)
                .filter(Objects::nonNull)
                .orElse(null);
    }

    @Override
    public Telefonnummer convertToEntityAttribute(String dbData) {
        return switch (dbData){
            case null -> null;
            default -> new Telefonnummer(dbData);
        };
    }
}
