package com.example.ciuban_babatinca_pos.domain;

import com.example.ciuban_babatinca_pos.persistence.Converter.EmailConverter;
import com.example.ciuban_babatinca_pos.persistence.Converter.TelefonnummerConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.convert.threeten.Jsr310JpaConverters;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

@Entity
@Table(name="kaeufer")
public class Kaeufer extends Person {


    @Convert(converter = TelefonnummerConverter.class)
    private Telefonnummer telefonnummer;
    @Convert(converter = EmailConverter.class)
    private Email email;

    @Embedded
    private Adresse adresse;



}
