package com.example.ciuban_babatinca_pos.commands.AutoCommands;

import jakarta.validation.constraints.NotNull;

public record AutoUpdateVorbesitzerCommand(
        @NotNull
        Long autoId,
        @NotNull
        Integer vorbesitzer
) {
}
