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

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "typ", discriminatorType = DiscriminatorType.STRING)
@Table (name = "personen")
public class Person  {

    @EmbeddedId
    private PersonId id;

    protected String vorname;
    protected String nachname;
    protected LocalDate geburtsdatum;

    @Convert(converter = TelefonnummerConverter.class)
    protected Telefonnummer telefonnummer;
    @Convert(converter = EmailConverter.class)
    protected  Email email;

    @Embeddable
    public static record PersonId (@GeneratedValue @NotNull Long id) {}


    public Person(String vorname, String nachname, LocalDate geb, Telefonnummer tel, Email email) {
        this.vorname = vorname;
        this.nachname = nachname;
        this.geburtsdatum = geb;
        this.telefonnummer = tel;
        this.email = email;
    }
}
