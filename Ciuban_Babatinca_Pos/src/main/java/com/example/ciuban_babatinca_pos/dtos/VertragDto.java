package com.example.ciuban_babatinca_pos.dtos;

import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.Vertrag;

public record VertragDto(
        AutoDto auto,
        KaeuferDto kaeufer,
        MitarbeiterDto verkaeufer
) {
    public VertragDto (Vertrag v){
        this (
                new AutoDto(v.getAuto()),
                new KaeuferDto(v.getKaeufer()),
                new MitarbeiterDto(v.getVerkaeufer())
        );
    }
}
