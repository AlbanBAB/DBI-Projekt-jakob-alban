package com.example.ciuban_babatinca_pos.commands.AutoCommands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AutoUpdateFarbeCommand(
        @NotNull
        Long autoId,
        @NotBlank
        String farbe
) {
}
