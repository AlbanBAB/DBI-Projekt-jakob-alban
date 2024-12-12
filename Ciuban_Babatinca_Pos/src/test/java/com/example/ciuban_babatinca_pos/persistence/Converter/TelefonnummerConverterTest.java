package com.example.ciuban_babatinca_pos.persistence.Converter;

import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class TelefonnummerConverterTest {

    private TelefonnummerConverter converter = new TelefonnummerConverter();

    @Test
    void when_convert_a_valid_telefonnummer_to_db_value_returns_content(){
        //arrange
        String telefonnummerValue = "+430123456789";
        var telefonnummer = new Telefonnummer(telefonnummerValue);

        //act
        String convertedValue = converter.convertToDatabaseColumn(telefonnummer);

        //assert
        assertThat(convertedValue).isEqualTo(telefonnummerValue);
    }

    @Test
    void when_convert_a_null_telefonnummer_to_db_value_returns_null(){
        //expect
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
    }

    @Test
    void when_convert_a_valid_telefonnummer_value_to_a_telefonnummer_instance(){
        //arrange
        String telefonnummerValue = "+430123456789";

        //act
        var telefonnummer = converter.convertToEntityAttribute(telefonnummerValue);

        //assert
        assertThat(telefonnummer.value()).isEqualTo(telefonnummerValue);
    }

    @Test
    void when_convert_a_null_telefonnummer_value_to_a_telefonnummer_returns_null(){
        //expect
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }

}