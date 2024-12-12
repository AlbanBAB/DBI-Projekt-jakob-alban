package com.example.ciuban_babatinca_pos.persistence.Converter;

import com.example.ciuban_babatinca_pos.domain.Getriebe;
import com.example.ciuban_babatinca_pos.domain.MitarbeiterTyp;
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
class MitarbeiterTypConverterTest {

    private MitarbeiterTypConverter converter = new MitarbeiterTypConverter();

    @Nested
    class convert_enum_instance_to_db_value{
        @Test
        void can_convert_enum_to_db_value(){
            assertThat(converter.convertToDatabaseColumn(MitarbeiterTyp.WERKSTATTMECHANIKER)).isEqualTo('W');
            assertThat(converter.convertToDatabaseColumn(MitarbeiterTyp.AUFSICHT)).isEqualTo('A');
            assertThat(converter.convertToDatabaseColumn(MitarbeiterTyp.VERKAUEFER)).isEqualTo('V');
            assertThat(converter.convertToDatabaseColumn(MitarbeiterTyp.PUTZKRAFT)).isEqualTo('P');
            assertThat(converter.convertToDatabaseColumn(MitarbeiterTyp.SERVICE)).isEqualTo('S');
            assertThat(converter.convertToDatabaseColumn(MitarbeiterTyp.MANAGER)).isEqualTo('M');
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
        void can_convert_db_value_when_valid_literal_is_provided(Character literal, MitarbeiterTyp mitarbeiterTyp){
            assertThat(converter.convertToEntityAttribute(literal)).isEqualTo(mitarbeiterTyp);
        }
        static Stream<Arguments> can_convert_db_value_when_valid_literal_is_provided(){
            return Stream.of(
                    Arguments.of('W', MitarbeiterTyp.WERKSTATTMECHANIKER),
                    Arguments.of('A', MitarbeiterTyp.AUFSICHT),
                    Arguments.of('V', MitarbeiterTyp.VERKAUEFER),
                    Arguments.of('P', MitarbeiterTyp.PUTZKRAFT),
                    Arguments.of('S', MitarbeiterTyp.SERVICE),
                    Arguments.of('M', MitarbeiterTyp.MANAGER)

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
                .hasMessageContaining(MitarbeiterTyp.class.getSimpleName())
                .hasMessageContaining("' in the DB. Valid values are [")
                .hasMessageContaining(MitarbeiterTypConverter.valid_values)
                .hasMessageEndingWith("]");
    }
}