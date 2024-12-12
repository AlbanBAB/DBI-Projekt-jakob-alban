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
@AllArgsConstructor
@Builder

@Entity
@Table(name="mitarbeiter")
public class Mitarbeiter extends Person{

    @Convert(converter = EmailConverter.class)
    private Email email;

    @Column(columnDefinition = MitarbeiterTypConverter.COLUMN_DEFINITION)
    private MitarbeiterTyp Mitarbeiter;

}
