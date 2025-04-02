package com.example.ciuban_babatinca_pos.commands.PersonCommands;

import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PersonCreateCommand(
        @NotBlank 
        String vorname,
        @NotBlank
        String nachname,
        LocalDate geb,
        @NotNull
        Telefonnummer tel,
        @NotNull
        Email email,
        @NotNull
        Adresse adresse
        ) {
}
