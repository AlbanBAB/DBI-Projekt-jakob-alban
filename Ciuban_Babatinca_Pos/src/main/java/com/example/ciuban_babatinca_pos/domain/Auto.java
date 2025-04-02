package com.example.ciuban_babatinca_pos.domain;

import com.example.ciuban_babatinca_pos.persistence.Converter.KennzeichenConverter;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;


import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Entity
@Table(name = "autos")
public class Auto {

    @EmbeddedId
    private AutoId autoId;

    @Convert(converter = KennzeichenConverter.class)
    private Kennzeichen kennzeichen;

    private LocalDate garantie;
    private String farbe;
    private Integer vorbesitzer;

    @Embedded
    private Modell modell;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(foreignKey = @ForeignKey(name = "FK_autos_2_kaeufer"))
    public Kaeufer besitzer;

    @Embeddable
    public static record AutoId(@NotNull @GeneratedValue long id) {
    }
}
