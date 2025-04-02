package com.example.ciuban_babatinca_pos.commands.KaeuferCommands;

import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import jakarta.validation.constraints.NotNull;

public record KaeuferUpdateTelCommand(
        @NotNull
        Long kaeuferId,
        @NotNull
        Telefonnummer tel
) {
}
