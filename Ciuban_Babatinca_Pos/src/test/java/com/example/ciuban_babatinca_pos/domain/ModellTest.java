package com.example.ciuban_babatinca_pos.domain;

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
class ModellTest {

    @ParameterizedTest
    @MethodSource
    void can_create_for_valid_values(String marke, String modell, int leistung, int sitze, Karosserie karosserie, Getriebe getriebe) {
        assertThat(new Modell(marke, modell, leistung, sitze, karosserie, getriebe)).isNotNull();
    }

    static Stream<Arguments> can_create_for_valid_values(){
        return Stream.of(
                Arguments.of("Audi", "RS7", 380, 4, Karosserie.LIMOUSINE, Getriebe.AUTOMATIK),
                Arguments.of("Mercedes", "S63", 350, 5, Karosserie.LIMOUSINE, Getriebe.AUTOMATIK),
                Arguments.of("BMW", "X4", 245, 5, Karosserie.SUV, Getriebe.AUTOMATIK),
                Arguments.of("Mitsubishi", "Lancer", 180, 4, Karosserie.COUPE, Getriebe.MANUELL),
                Arguments.of("Mini", "Cooper", 120, 4, Karosserie.KOMPAKT, Getriebe.MANUELL),
                Arguments.of("Ferrari", "Portofino", 660, 2, Karosserie.CABRIO, Getriebe.AUTOMATIK)
        );
    }


    @ParameterizedTest
    @MethodSource
    void throws_null_exception_if_null_value(Exception ex) {
        assertEquals("Kein Wert darf null betragen", ex.getMessage());
    }

    static Stream<Arguments> throws_null_exception_if_null_value(){
        return Stream.of(
                Arguments.of(assertThrows(Modell.ModellException.class, () -> new Modell(null, "RS7", 380, 4, Karosserie.LIMOUSINE, Getriebe.AUTOMATIK))),
                Arguments.of(assertThrows(Modell.ModellException.class, () -> new Modell("Audi", null, 380, 4, Karosserie.LIMOUSINE, Getriebe.AUTOMATIK))),
                Arguments.of(assertThrows(Modell.ModellException.class, () -> new Modell("Audi", "RS7", 380, 4, null, Getriebe.AUTOMATIK))),
                Arguments.of(assertThrows(Modell.ModellException.class, () -> new Modell("Audi", "RS7", 380, 4, Karosserie.LIMOUSINE, null)))
                );
    }

    @ParameterizedTest
    @MethodSource
    void when_invalid_format_throw_exception_sitze(Exception ex) {
        assertEquals("Es gibt min 1 und max 7 Sitze", ex.getMessage());
    }

    static Stream<Arguments> when_invalid_format_throw_exception_sitze(){
        return Stream.of(
                Arguments.of(assertThrows(Modell.ModellException.class, () -> new Modell("Volkswagen", "Golf", 90, 0, Karosserie.KOMPAKT, Getriebe.MANUELL))),
                Arguments.of(assertThrows(Modell.ModellException.class, () -> new Modell("Volkswagen", "Golf", 90, 300, Karosserie.KOMPAKT, Getriebe.MANUELL)))
        );
    }

    @Test
    void when_valid_format_doesnt_throw_exception() {
        //arange
        String marke = "Nissan";
        String modell = "GTR";
        int leistung = 480;
        int sitze = 2;
        Karosserie karosserie = Karosserie.COUPE;
        Getriebe getriebe = Getriebe.MANUELL;

        //assert
        assertAll(() -> new Modell(marke, modell, leistung, sitze, karosserie, getriebe));
    }

    @Test
    void when_invalid_format_throw_exception_marke() {
        assertEquals("Marke darf nur Buchstaben beinhalten", assertThrows(Modell.ModellException.class, () -> new Modell("Volkswagen123", "Golf", 90, 5, Karosserie.KOMPAKT, Getriebe.MANUELL)).getMessage());
    }

    @Test
    void when_invalid_format_throw_exception_modell() {
        assertEquals("Modell darf keine Sonderzeichen beinhalten", assertThrows(Modell.ModellException.class, () -> new Modell("Volkswagen", "Golf!!!", 90, 5, Karosserie.KOMPAKT, Getriebe.MANUELL)).getMessage());
    }

    @Test
    void when_invalid_format_throw_exception_leistung() {
        assertEquals("Leistung muss mindestens 5PS betragen", assertThrows(Modell.ModellException.class, () -> new Modell("Volkswagen", "Golf", -999, 5, Karosserie.KOMPAKT, Getriebe.MANUELL)).getMessage());
    }



}