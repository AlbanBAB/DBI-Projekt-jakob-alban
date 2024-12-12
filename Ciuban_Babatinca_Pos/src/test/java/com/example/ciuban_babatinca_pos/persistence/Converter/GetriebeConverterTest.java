package com.example.ciuban_babatinca_pos.persistence.Converter;

import com.example.ciuban_babatinca_pos.domain.Getriebe;
import com.example.ciuban_babatinca_pos.persistence.exceptions.DataQualityException;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import javax.print.attribute.standard.OrientationRequested;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.junit.jupiter.api.Assertions.*;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class GetriebeConverterTest {

    private GetriebeConverter converter = new GetriebeConverter();

    @Nested
    class convert_enum_instance_to_db_value{
        @Test
        void can_convert_enum_to_db_value(){
            assertThat(converter.convertToDatabaseColumn(Getriebe.MANUELL)).isEqualTo('M');
            assertThat(converter.convertToDatabaseColumn(Getriebe.AUTOMATIK)).isEqualTo('A');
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
        void can_convert_db_value_when_valid_literal_is_provided(Character literal, Getriebe getriebe){
            assertThat(converter.convertToEntityAttribute(literal)).isEqualTo(getriebe);
        }
        static Stream<Arguments> can_convert_db_value_when_valid_literal_is_provided(){
            return Stream.of(
                    Arguments.of('M', Getriebe.MANUELL),
                    Arguments.of('A', Getriebe.AUTOMATIK)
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
        .hasMessageContaining(Getriebe.class.getSimpleName())
        .hasMessageContaining("' in the DB. Valid values are [")
        .hasMessageContaining(GetriebeConverter.valid_values)
        .hasMessageEndingWith("]");
}
}