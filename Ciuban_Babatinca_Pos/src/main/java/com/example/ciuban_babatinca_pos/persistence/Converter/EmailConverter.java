package com.example.ciuban_babatinca_pos.persistence.Converter;

import com.example.ciuban_babatinca_pos.domain.Email;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Objects;
import java.util.Optional;

@Converter(autoApply = true)
public class EmailConverter implements AttributeConverter<Email, String> {


    @Override
    public String convertToDatabaseColumn(Email email) {
        return Optional.ofNullable(email)
                .map(Email::value)
                .filter(Objects::nonNull)
                .orElse(null);
    }

    @Override
    public Email convertToEntityAttribute(String dbData) {
        return switch (dbData){
            case null -> null;
            default -> new Email(dbData);
        };
    }
}
