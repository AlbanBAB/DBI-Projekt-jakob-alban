package com.example.ciuban_babatinca_pos.dtos;

import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;

public record KaeuferDto(
        Long id,
        String vorname,
        String nachname,
        String tel,
        String email,
        Adresse adresse
) {

    public KaeuferDto(Kaeufer k) {
        this(k.getId() != null ? k.getId().id() : null,
                k.getVorname(),
                k.getNachname(),
                k.getTelefonnummer().value(),
                k.getEmail().value(),
                k.getAdresse()
        );
    }
}
