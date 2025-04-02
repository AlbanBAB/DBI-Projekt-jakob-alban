package com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands;

import com.example.ciuban_babatinca_pos.domain.Email;
import jakarta.validation.constraints.NotNull;

public record MitarbeiterUpdateEmailCommand(
        @NotNull
        Long mitarbeiterId,
        @NotNull
        Email email
) {
}
