package com.example.ciuban_babatinca_pos.commands.KaeuferCommands;

import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record KaeuferCreateCommand(
        @NotBlank
        String vorname,
        @NotBlank
        String nachname,
        @NotNull
        Telefonnummer tel,
        @NotNull
        Email email,
        @NotNull
        Adresse adresse
) {
}
