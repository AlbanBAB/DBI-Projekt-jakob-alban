package com.example.ciuban_babatinca_pos.commands.VertragCommands;

import jakarta.validation.constraints.NotNull;

public record VertragUpdateAutoCommand(
        @NotNull
        Long vertragId,
        @NotNull
        Long autoId
) {
}
