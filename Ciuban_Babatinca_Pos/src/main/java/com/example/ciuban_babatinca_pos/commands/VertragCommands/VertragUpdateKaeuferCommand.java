package com.example.ciuban_babatinca_pos.commands.VertragCommands;

import jakarta.validation.constraints.NotNull;

public record VertragUpdateKaeuferCommand(
        @NotNull
        Long vertragId,
        @NotNull
        Long KaeuferId
) {
}
