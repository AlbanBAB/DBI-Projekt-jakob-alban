package com.example.ciuban_babatinca_pos.domain;

import com.example.ciuban_babatinca_pos.persistence.Converter.EmailConverter;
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
@Entity
@DiscriminatorValue("MITARBEITER")
public class Mitarbeiter extends Person{

    @Column(columnDefinition = MitarbeiterTypConverter.COLUMN_DEFINITION)
    private MitarbeiterTyp mitarbeiterTyp;

    public Mitarbeiter(String vorname, String nachname, Telefonnummer tel, Email email, MitarbeiterTyp typ) {
        this.vorname = vorname;
        this.nachname = nachname;
        this.telefonnummer = tel;
        this.email = email;
        this.mitarbeiterTyp = typ;
    }

}
