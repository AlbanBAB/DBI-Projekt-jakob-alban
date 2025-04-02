

package com.example.ciuban_babatinca_pos.dtos;
import com.example.ciuban_babatinca_pos.domain.Auto;
import com.example.ciuban_babatinca_pos.domain.Kennzeichen;
import com.example.ciuban_babatinca_pos.domain.Modell;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public record AutoDto(
        Long id,
        Kennzeichen kennzeichen,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate garantie,
        String farbe,
        int vorbesitzer,
        Modell modell,
        KaeuferDto besitzer
) {
    public AutoDto(Auto a){
        this(   a.getAutoId() != null ? a.getAutoId().id() : null,
                a.getKennzeichen(),
                a.getGarantie(),
                a.getFarbe(),
                a.getVorbesitzer(),
                a.getModell(),
                new KaeuferDto(a.getBesitzer()));
    }
}
