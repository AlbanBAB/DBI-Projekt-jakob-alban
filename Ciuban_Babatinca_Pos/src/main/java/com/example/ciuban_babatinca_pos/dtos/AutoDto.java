package com.example.ciuban_babatinca_pos.dtos;
import com.example.ciuban_babatinca_pos.domain.Auto;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Kennzeichen;
import com.example.ciuban_babatinca_pos.domain.Modell;

import java.time.LocalDate;

public record AutoDto(
        Kennzeichen kennzeichen,
        LocalDate garantie,
        String farbe,
        int vorbesitzer,
        Modell modell,
        KaeuferDto besitzer
) {
    public AutoDto(Auto a){
        this(a.getKennzeichen(),
                a.getGarantie(),
                a.getFarbe(),
                a.getVorbesitzer(),
                a.getModell(),
                new KaeuferDto(a.getBesitzer()));
    }
}
