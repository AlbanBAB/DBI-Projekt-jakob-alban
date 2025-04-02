package com.example.ciuban_babatinca_pos.commands.PersonCommands;

import com.example.ciuban_babatinca_pos.domain.Email;
import jakarta.validation.constraints.NotNull;

public record PersonUpdateEmailCommand(
        @NotNull
        Long personId,
        @NotNull
        Email email
) {
}
