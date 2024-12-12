package com.example.ciuban_babatinca_pos.domain;

import com.example.ciuban_babatinca_pos.persistence.Converter.EmailConverter;
import com.example.ciuban_babatinca_pos.persistence.Converter.TelefonnummerConverter;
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
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@Table (name = "personen")
public class Person  {

    @EmbeddedId
    private PersonId id;

    private String vorname;
    private String nachname;
    private LocalDate Geburtsdatum;

    @Convert(converter = TelefonnummerConverter.class)
    private Telefonnummer telefonnummer;
    @Convert(converter = EmailConverter.class)
    private  Email email;

    public record PersonId (@GeneratedValue @NotNull Long id) {}
}
