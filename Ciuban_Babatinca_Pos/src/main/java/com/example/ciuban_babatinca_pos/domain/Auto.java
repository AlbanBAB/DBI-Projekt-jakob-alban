package com.example.ciuban_babatinca_pos.domain;

import com.example.ciuban_babatinca_pos.persistence.Converter.KennzeichenConverter;
import com.fasterxml.jackson.databind.jsonschema.JsonSerializableSchema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.convert.threeten.Jsr310JpaConverters;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

@Entity
@Table(name = "autos")
public class Auto {

    @EmbeddedId
    private AutoId autoId;

    @Convert(converter = KennzeichenConverter.class)
    private Kennzeichen kennzeichen;

    private LocalDate garantie;
    private String farbe;
    private int vorbesitzer;

    @Embedded
    private Modell modell;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(foreignKey = @ForeignKey(name = "FK_autos_2_kaeufer"))
    public Kaeufer besitzer;

    public static record AutoId(@NotNull @GeneratedValue long id) {
    }
}
