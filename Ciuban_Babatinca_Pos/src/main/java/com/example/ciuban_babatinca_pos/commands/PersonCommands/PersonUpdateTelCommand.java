package com.example.ciuban_babatinca_pos.commands.PersonCommands;

import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import jakarta.validation.constraints.NotNull;

public record PersonUpdateTelCommand(
        @NotNull
        Long personId,
        @NotNull
        Telefonnummer tel
) {
}
