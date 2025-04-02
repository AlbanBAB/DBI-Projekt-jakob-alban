package com.example.ciuban_babatinca_pos.commands.GarageCommands;

import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.domain.Modell;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GarageCreateCommand(
        String bezeichnung,
        @NotNull
        int plaetze,
        @NotNull
        Adresse adresse,
        @NotNull
        Long mitarbeiterId
) {
}
