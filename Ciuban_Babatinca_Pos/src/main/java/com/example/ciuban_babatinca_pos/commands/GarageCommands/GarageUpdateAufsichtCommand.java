package com.example.ciuban_babatinca_pos.commands.GarageCommands;

import jakarta.validation.constraints.NotNull;

public record GarageUpdateAufsichtCommand(
        @NotNull
        Long garageId,
        @NotNull
        Long mitarbeiterId
) {
}
