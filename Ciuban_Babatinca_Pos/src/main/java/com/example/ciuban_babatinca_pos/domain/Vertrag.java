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

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

@Entity
@Table(name="vertrag")
public class Vertrag  {
    @EmbeddedId
    private VertragId id;
    // Auto auto
    // Kaeufer kaeufer
    // Mitarbeiter verkauefer


    public record VertragId (@GeneratedValue @NotNull Long id){}
}
