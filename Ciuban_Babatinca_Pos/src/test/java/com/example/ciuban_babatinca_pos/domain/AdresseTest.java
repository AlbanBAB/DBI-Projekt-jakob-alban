package com.example.ciuban_babatinca_pos.domain;

import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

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



}