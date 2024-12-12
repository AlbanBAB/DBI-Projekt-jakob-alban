package com.example.ciuban_babatinca_pos.persistence.Converter;

import com.example.ciuban_babatinca_pos.domain.Kennzeichen;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class KennzeichenConverterTest {

    private KennzeichenConverter converter = new KennzeichenConverter();

    @Test
    void when_convert_a_valid_kennzeichen_to_db_value_returns_content(){
        //arrange
        String kennzeichenValue = "W12345XY";
        var kennzeichen = new Kennzeichen(kennzeichenValue);

        //act
        String convertedValue = converter.convertToDatabaseColumn(kennzeichen);

        //assert
        assertThat(convertedValue).isEqualTo(kennzeichenValue);
    }

    @Test
    void when_convert_a_null_kennzeichen_to_db_value_returns_null(){
        //expect
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
    }

    @Test
    void when_convert_a_valid_kennzeichen_value_to_a_kennzeichen_instance(){
        //arrange
        String kennzeichenValue = "W12345XY";

        //act
        var kennzeichen = converter.convertToEntityAttribute(kennzeichenValue);

        //assert
        assertThat(kennzeichen.value()).isEqualTo(kennzeichenValue);
    }

    @Test
    void when_convert_a_null_kennzeichen_value_to_a_kennzeichen_returns_null(){
        //expect
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }


}