package com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands;

import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import jakarta.validation.constraints.NotNull;

public record MitarbeiterUpdateTelCommand(
        @NotNull
        Long mitarbeiterId,
        @NotNull
        Telefonnummer tel
) {
}
