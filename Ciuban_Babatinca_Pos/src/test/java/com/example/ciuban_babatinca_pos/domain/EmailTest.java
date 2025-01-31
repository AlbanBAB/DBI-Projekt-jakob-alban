package com.example.ciuban_babatinca_pos.domain;

import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

import static org.assertj.core.api.Assertions.*;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class EmailTest {

    @Test
    void when_instantiated_with_null_throws_appropriate_exception() {
        Email.EmailException ex = assertThrows(Email.EmailException.class, ()->new Email(null));
        assertEquals("Email darf nicht null sein", ex.getMessage());
    }

    @Test
    void when_instantiated_with_invalid_format_throws_appropriate_exception() {
        assertThatThrownBy(()->new Email("w1"))
                .isInstanceOf(Email.EmailException.class)
                .hasMessage("Ungültiges Email-Format");
    }

    @Test
    void when_instantiated_with_valid_format_doesnt_throws_exception() {
        //arrange act
        String t = "david@gmail.com";
        //assert
        assertAll(() -> new Email(t));
    }

}