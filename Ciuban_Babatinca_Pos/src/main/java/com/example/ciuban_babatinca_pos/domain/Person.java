package com.example.ciuban_babatinca_pos.domain;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Table;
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
@Table(name="Person")
public class Person  {
    @EmbeddedId
    private PersonId id;
    private String vorname;
    private String nachname;
    private LocalDate Geburtsdatum;
    // private Telefonnummer telefonnummer;
    // Email: email

    public record PersonId (@GeneratedValue @NotNull Long id) {}
}
