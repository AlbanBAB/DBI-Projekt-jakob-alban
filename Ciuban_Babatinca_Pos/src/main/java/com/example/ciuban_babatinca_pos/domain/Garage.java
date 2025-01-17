package com.example.ciuban_babatinca_pos.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.AbstractPersistable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

@Entity
@Table(name="garagen")
public class Garage {

    @EmbeddedId
    private GarageID id;

    private String bezeichnung;
    private int plaetze;

    @Embedded
    private Adresse adresse;

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(foreignKey = @ForeignKey(name = "FK_garage_2_mitarbeiter"))
    private Mitarbeiter aufsicht;


    @Embeddable
    public static record GarageID(@GeneratedValue @NotNull Long id) {
    }
}