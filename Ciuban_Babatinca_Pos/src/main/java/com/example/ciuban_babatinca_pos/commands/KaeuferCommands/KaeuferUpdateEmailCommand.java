package com.example.ciuban_babatinca_pos.commands.KaeuferCommands;

import com.example.ciuban_babatinca_pos.domain.Email;
import jakarta.validation.constraints.NotNull;

public record KaeuferUpdateEmailCommand(
        @NotNull
        Long kaeuferId,
        @NotNull
        String email
) {
}
