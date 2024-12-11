package com.example.ciuban_babatinca_pos.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

@Entity
@Table(name = "auto")
public class Auto {

    @EmbeddedId
    private AutoId autoId;

    @Embedded
    private Kennzeichen kennzeichen;

    private LocalDate garantie;
    private String farbe;
    private int vorbesitzer;
    //public modell Modell;
    //public Kauefer besitzer;

    private record AutoId(@NotNull @GeneratedValue long id) {
    }
}
