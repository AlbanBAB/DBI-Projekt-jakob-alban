package com.example.ciuban_babatinca_pos.domain;

import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;


@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class TelefonnummerTest {

    @Test
    void when_instantiated_with_null_throws_appropriate_exception() {
        Telefonnummer.TelefonnummerException ex = assertThrows(Telefonnummer.TelefonnummerException.class, ()->new Telefonnummer(null));
        assertEquals("Telefonnummer darf nicht null sein", ex.getMessage());
    }

    @Test
    void when_instantiated_with_invalid_format_throws_appropriate_exception() {
        assertThatThrownBy(()->new Telefonnummer("w1"))
                .isInstanceOf(Telefonnummer.TelefonnummerException.class)
                .hasMessage("Telefonnummer entspricht nicht dem erwarteten Format");
    }

    @Test
    void when_instantiated_with_valid_format_doesnt_throws_exception() {
        //arrange act
        String t = "+430123456789";
        //assert
        assertAll(() -> new Telefonnummer(t));
    }

}