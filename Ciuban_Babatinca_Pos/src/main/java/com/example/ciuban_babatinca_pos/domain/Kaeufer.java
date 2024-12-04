package com.example.ciuban_babatinca_pos.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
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
@Table(name="kaeufer")
public class Kaeufer extends AbstractPersistable<Long> {

    private String vorname;
    private String nachname;
    private LocalDate geburtdsdatum;
    // Telefonnummer telefonnummer
    // Email email
    // Adresse adresse

}
