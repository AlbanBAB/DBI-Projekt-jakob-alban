package com.example.ciuban_babatinca_pos.domain;

import com.example.ciuban_babatinca_pos.persistence.Converter.EmailConverter;
import com.example.ciuban_babatinca_pos.persistence.Converter.KarosserieConverter;
import com.example.ciuban_babatinca_pos.persistence.Converter.MitarbeiterTypConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;
@Getter
@Data
@NoArgsConstructor
@Entity
@DiscriminatorValue("MITARBEITER")
public class Mitarbeiter extends Person{

    @Convert(converter= MitarbeiterTypConverter.class)
    private MitarbeiterTyp mitarbeiterTyp;

    public Mitarbeiter(String vorname, String nachname, Telefonnummer tel, Email email, MitarbeiterTyp typ) {
        this.vorname = vorname;
        this.nachname = nachname;
        this.telefonnummer = tel;
        this.email = email;
        this.mitarbeiterTyp = typ;
    }

}
