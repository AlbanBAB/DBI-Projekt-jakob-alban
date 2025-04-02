package com.example.ciuban_babatinca_pos.commands.KaeuferCommands;

import com.example.ciuban_babatinca_pos.domain.Adresse;
import jakarta.validation.constraints.NotNull;

public record KaeuferUpdateAdresseCommand(
        @NotNull
        Long kaeuferId,
        @NotNull
        Adresse adresse
) {
}
