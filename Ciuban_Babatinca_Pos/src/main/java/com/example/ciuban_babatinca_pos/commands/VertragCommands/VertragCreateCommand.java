package com.example.ciuban_babatinca_pos.commands.VertragCommands;

import jakarta.validation.constraints.NotNull;

public record VertragCreateCommand(
        @NotNull
        Long autoId,
        @NotNull
        Long kaeuferId,
        @NotNull
        Long mitarbeiterId
) {
}
