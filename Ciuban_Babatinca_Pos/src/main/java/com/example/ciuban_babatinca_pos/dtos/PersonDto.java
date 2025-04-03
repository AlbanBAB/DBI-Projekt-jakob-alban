package com.example.ciuban_babatinca_pos.dtos;

import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public record PersonDto(
        String vorname,
        String nachname,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        String geb,
        Telefonnummer tel,
        Email email
) {
    public PersonDto (Person p){
        this(
                p.getVorname(),
                p.getNachname(),
                p.getGeburtsdatum().toString(),
                p.getTelefonnummer(),
                p.getEmail()
        );
    }
}
