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
@Table(name="Garage")
public class Garage {


    @EmbeddedId
    private GarageID id;

    private String bezeichnung;
    private int plaetze;

    //private Adresse adresse
    //private Mitarbeiter aufsicht


    @Embeddable

    public record GarageID(@GeneratedValue @NotNull Long id) {
    }
}