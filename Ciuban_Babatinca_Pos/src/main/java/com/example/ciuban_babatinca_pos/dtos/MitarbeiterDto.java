package com.example.ciuban_babatinca_pos.dtos;

import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.MitarbeiterTyp;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;

public record MitarbeiterDto(
        Long id,
        String vorname,
        String nachname,
        Telefonnummer tel,
        Email email,
        MitarbeiterTyp typ
) {
    public MitarbeiterDto(Mitarbeiter m){
        this(
                m.getId() != null ? m.getId().id() : null,
                m.getVorname(),
                m.getNachname(),
                m.getTelefonnummer(),
                m.getEmail(),
                m.getMitarbeiterTyp()
        );
    }
}
