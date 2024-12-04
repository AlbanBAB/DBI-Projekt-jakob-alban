package com.example.ciuban_babatinca_pos.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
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
public class Garage extends AbstractPersistable<Long> {



    private String bezeichnung;
    private int plaetze;

    //public Adresse adresse
    //public Mitarbeiter aufsicht
}
