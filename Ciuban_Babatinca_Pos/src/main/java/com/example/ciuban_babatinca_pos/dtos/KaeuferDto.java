package com.example.ciuban_babatinca_pos.dtos;

import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;

public record KaeuferDto(
        Long id,
        String vorname,
        String nachname,
        Telefonnummer tel,
        Email email,
        Adresse adresse
) {

    public KaeuferDto(Kaeufer k) {
        this(k.getId() != null ? k.getId().id() : null,
                k.getVorname(),
                k.getNachname(),
                k.getTelefonnummer(),
                k.getEmail(),
                k.getAdresse()
        );
    }
}
