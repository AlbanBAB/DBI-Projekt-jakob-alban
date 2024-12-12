package com.example.ciuban_babatinca_pos.persistence.exceptions;

import com.example.ciuban_babatinca_pos.persistence.Converter.GetriebeConverter;

import javax.xml.crypto.Data;

public class DataQualityException extends RuntimeException {


    private final Character literal;
    private final Class<? extends Enum<?>> enumClass;
    private final String validValues;


    public DataQualityException(String msg, Character literal, Class<? extends Enum<?>> enumClass, String validValues) {
        super(msg);

        this.literal = literal;
        this.enumClass = enumClass;
        this.validValues = validValues;
    }


    public static DataQualityException forUnsupportedEnumLiteral(Character literal, Class<? extends Enum<?>> EnumClass, String validValues) {
            String msg = "Detected an unsupported enum literal '%c' for the enum class '%s' in the DB. Valid values are [%s]".formatted(literal, EnumClass.getSimpleName(),validValues);
            return new DataQualityException(msg, literal, EnumClass, validValues);
        }
    }

