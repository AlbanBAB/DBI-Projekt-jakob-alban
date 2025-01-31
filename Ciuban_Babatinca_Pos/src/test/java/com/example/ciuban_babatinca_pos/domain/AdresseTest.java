package com.example.ciuban_babatinca_pos.domain;

import jakarta.persistence.Embeddable;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

import static org.assertj.core.api.Assertions.*;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class AdresseTest {

    @ParameterizedTest
    @MethodSource
    void can_create_for_valid_values(String ort, String plz, String strasse, String hausnr) {
        assertThat(new Adresse(ort, plz, strasse, hausnr)).isNotNull();
    }

    static Stream<Arguments> can_create_for_valid_values(){
        return Stream.of(
          Arguments.of("Wien", "1050", "Spengergasse", "20"),
          Arguments.of("Graz", "1111B", "Spengergasse", "20b"),
          Arguments.of("Linz", "1151", "Spengergasse", "20c"),
          Arguments.of("Lienz", "1152", "Spengergasseee", "20d")
         );
    }


    @ParameterizedTest
    @MethodSource
    void throws_null_exception_if_null_value(Exception ex) {
        assertEquals("Kein Wert darf null betragen", ex.getMessage());
    }

    static Stream<Arguments> throws_null_exception_if_null_value(){
        return Stream.of(
                Arguments.of(assertThrows(Adresse.AdresseException.class, () -> new Adresse(null, "1050", "Spengergasse", "20"))),
                Arguments.of(assertThrows(Adresse.AdresseException.class, () -> new Adresse("Wien", null, "Spengergasse", "20"))),
                Arguments.of(assertThrows(Adresse.AdresseException.class, () -> new Adresse("Wien", "1050", null, "20"))),
                Arguments.of(assertThrows(Adresse.AdresseException.class, () -> new Adresse("Wien", "1050", "Spengergasse", null)))
        );
    }

    @Test
    void when_valid_format_doesnt_throw_exception() {
        //arange act
        String ort = "Wien";
        String plz = "1050";
        String strasse = "Spengergasse";
        String hausnr = "20";

        //assert
        assertAll(() -> new Adresse(ort, plz, strasse, hausnr));
    }

    @Test
    void when_invalid_format_throw_exception_ort() {
        assertEquals("Ort darf keine Sonderzeichen beinhalten", assertThrows(Adresse.AdresseException.class, () -> new Adresse("Wien!!!", "1050", "Spengergasse", "20")).getMessage());
    }

    @Test
    void when_invalid_format_throw_exception_plz() {
        assertEquals("Plz darf keine Sonderzeichen beinhalten", assertThrows(Adresse.AdresseException.class, () -> new Adresse("Wien", "1050!!!", "Spengergasse", "20")).getMessage());
    }
    @Test
    void when_invalid_format_throw_exception_strasse() {
        assertEquals("Strasse darf keine Sonderzeichen beinhalten", assertThrows(Adresse.AdresseException.class, () -> new Adresse("Wien", "1050", "Spengergasse!!!", "20")).getMessage());
    }

    @Test
    void when_invalid_format_throw_exception_hausnr() {
        assertEquals("Hausnr darf keine Sonderzeichen beinhalten", assertThrows(Adresse.AdresseException.class, () -> new Adresse("Wien", "1050", "Spengergasse", "20!!!")).getMessage());
    }

    static Stream<Arguments> can_create_for_valid_values_assertJ(){
        return Stream.of(
                Arguments.of("Wien", "1050", "Spengergasse", "20"),
                Arguments.of("Graz", "1111B", "Spengergasse", "20b"),
                Arguments.of("Linz", "1151", "Spengergasse", "20c"),
                Arguments.of("Lienz", "1152", "Spengergasseee", "20d")
        );
    }

    @ParameterizedTest
    @MethodSource
    void can_create_for_valid_values_assertJ(String ort, String plz, String strasse, String hausnr) {
        Adresse adresse = new Adresse(ort, plz, strasse, hausnr);
        assertThat(adresse)
            .isNotNull()
                .extracting(Adresse::ort, Adresse::plz, Adresse::strasse, Adresse::hausnr)
                .containsExactly(ort,plz,strasse,hausnr);
    }



}