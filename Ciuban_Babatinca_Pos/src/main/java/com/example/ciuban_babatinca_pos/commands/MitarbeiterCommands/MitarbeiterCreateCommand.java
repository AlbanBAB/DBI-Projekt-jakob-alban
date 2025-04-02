package com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands;

import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.MitarbeiterTyp;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MitarbeiterCreateCommand(
        @NotBlank
        String vorname,
        @NotBlank
        String nachname,
        @NotNull
        Telefonnummer tel,
        @NotNull
        Email email,
        MitarbeiterTyp typ
) {
}
