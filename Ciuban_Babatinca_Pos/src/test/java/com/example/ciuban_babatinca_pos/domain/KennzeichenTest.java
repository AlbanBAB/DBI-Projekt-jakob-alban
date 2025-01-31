package com.example.ciuban_babatinca_pos.domain;

import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.assertj.core.api.Assertions.*;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class KennzeichenTest {

    @Test
    void when_instantiated_with_null_throws_appropriate_exception() {
        Kennzeichen.KennzeichenException ex = assertThrows(Kennzeichen.KennzeichenException.class, ()->new Kennzeichen(null));
        assertEquals("Value darf nicht null sein", ex.getMessage());
    }


    @Test
    void when_instantiated_with_to_short_value_throws_appropriate_exception() {
        assertThatThrownBy(()->new Kennzeichen("w1"))
                .isInstanceOf(Kennzeichen.KennzeichenException.class)
                .hasMessage("Kennzeichen muss min 3 Zeichen haben");
    }

    @Test
    void when_instantiated_with_to_long_value_throws_appropriate_exception() {
        assertThatThrownBy(()->new Kennzeichen("w123456789"))
                .isInstanceOf(Kennzeichen.KennzeichenException.class)
                .hasMessage("Kennzeichen darf max 8 Zeichen haben");
    }


    @Test
    void when_instantiated_with_invalid_character_throws_appropriate_exception() {
        assertThatThrownBy(()->new Kennzeichen("w12!-32"))
                .isInstanceOf(Kennzeichen.KennzeichenException.class)
                .hasMessage("Kennzeichen dürfen keine Sonderzeichen beinhaltet");
    }


}