package com.example.ciuban_babatinca_pos.domain;

import com.example.ciuban_babatinca_pos.persistence.Converter.MitarbeiterTypConverter;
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
@Table(name="Mitarbeiter")
public class Mitarbeiter {
    @EmbeddedId
    private MitarbeiterID id;
    private String vorname;
    private String nachname;
    private LocalDate geburtsdatum;
    // Email email
    @Column(columnDefinition = MitarbeiterTypConverter.COLUMN_DEFINITION)
    MitarbeiterTyp Mitarbeiter;


    @Embeddable
    public record MitarbeiterID(@GeneratedValue @NotNull Long id){}
}
