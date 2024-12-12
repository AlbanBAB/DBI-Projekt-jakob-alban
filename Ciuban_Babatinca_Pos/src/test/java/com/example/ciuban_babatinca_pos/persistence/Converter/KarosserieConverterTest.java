package com.example.ciuban_babatinca_pos.persistence.Converter;

import com.example.ciuban_babatinca_pos.domain.Getriebe;
import com.example.ciuban_babatinca_pos.domain.Karosserie;
import com.example.ciuban_babatinca_pos.persistence.exceptions.DataQualityException;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class KarosserieConverterTest {

    private KarosserieConverter converter = new KarosserieConverter();

    @Nested
    class convert_enum_instance_to_db_value{
        @Test
        void can_convert_enum_to_db_value(){
            assertThat(converter.convertToDatabaseColumn(Karosserie.LIMOUSINE)).isEqualTo('L');
            assertThat(converter.convertToDatabaseColumn(Karosserie.COUPE)).isEqualTo('C');
            assertThat(converter.convertToDatabaseColumn(Karosserie.CABRIO)).isEqualTo('A');
            assertThat(converter.convertToDatabaseColumn(Karosserie.KOMPAKT)).isEqualTo('K');
            assertThat(converter.convertToDatabaseColumn(Karosserie.SUV)).isEqualTo('S');
            assertThat(converter.convertToDatabaseColumn(Karosserie.SONSTIGE)).isEqualTo('O');
        }

        @Test
        void can_convert_null()
        {
            assertThat(converter.convertToDatabaseColumn(null)).isNull();
        }
    }
    @Nested
    class convert_db_value_to_enum_instance{


        @ParameterizedTest
        @MethodSource
        void can_convert_db_value_when_valid_literal_is_provided(Character literal, Karosserie karosserie){
            assertThat(converter.convertToEntityAttribute(literal)).isEqualTo(karosserie);
        }
        static Stream<Arguments> can_convert_db_value_when_valid_literal_is_provided(){
            return Stream.of(
                    Arguments.of('L', Karosserie.LIMOUSINE),
                    Arguments.of('C', Karosserie.COUPE),
                    Arguments.of('A', Karosserie.CABRIO),
                    Arguments.of('K', Karosserie.KOMPAKT),
                    Arguments.of('S', Karosserie.SUV),
                    Arguments.of('O', Karosserie.SONSTIGE)
            );
        }


        @Test
        void can_convert_null(){
            assertThat(converter.convertToEntityAttribute(null)).isNull();
        }
    }

    @Test
    void cannot_convert_illegal_literal_but_throws_correct_exception(){
        Character illegalLiteral = 'X';
        assertThatThrownBy(() -> converter.convertToEntityAttribute(illegalLiteral))
                .isInstanceOf(DataQualityException.class)
                .hasMessageStartingWith("Detected an unsupported enum literal '")
                .hasMessageContaining(illegalLiteral.toString())
                .hasMessageContaining("' for the enum class '")
                .hasMessageContaining(Karosserie.class.getSimpleName())
                .hasMessageContaining("' in the DB. Valid values are [")
                .hasMessageContaining(KarosserieConverter.valid_values)
                .hasMessageEndingWith("]");
    }
}