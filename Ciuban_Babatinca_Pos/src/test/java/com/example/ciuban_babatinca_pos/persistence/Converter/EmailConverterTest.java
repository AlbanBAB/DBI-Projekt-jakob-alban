package com.example.ciuban_babatinca_pos.persistence.Converter;

import com.example.ciuban_babatinca_pos.domain.Email;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class EmailConverterTest {
    private EmailConverter converter = new EmailConverter();

    @Test
    void when_converd_a_valid_email_to_db_value_returns_content(){
        //arrange
        String emailValue = "david@gmail.at";
        var email = new Email(emailValue);

        //act
        String convertedValue = converter.convertToDatabaseColumn(email);

        //assert
        assertThat(convertedValue).isEqualTo(emailValue);
    }

    @Test
    void when_convert_a_null_email_to_db_value_returns_null(){
        //expect
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
    }

    @Test
    void when_convert_a_valid_email_value_to_a_email_instance(){
        //arrange
        String emailValue = "david@gmail.at";

        //act
        var email = converter.convertToEntityAttribute(emailValue);

        //assert
        assertThat(email.value()).isEqualTo(emailValue);
    }

    @Test
    void when_convert_a_null_email_value_to_a_email_returns_null(){
        //expect
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }



}