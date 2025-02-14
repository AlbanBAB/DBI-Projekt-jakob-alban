package com.example.ciuban_babatinca_pos.dtos;

import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.domain.Garage;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;

public record GarageDto(
        String bezeichnung,
        int plaetze,
        Adresse adresse,
        Mitarbeiter aufsicht
) {
    public GarageDto (Garage g) {
        this(g.getBezeichnung(),
                g.getPlaetze(),
                g.getAdresse(),
                g.getAufsicht()
        );
    }
}
