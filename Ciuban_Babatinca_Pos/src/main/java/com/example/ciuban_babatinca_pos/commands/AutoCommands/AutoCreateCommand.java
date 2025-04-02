package com.example.ciuban_babatinca_pos.commands.AutoCommands;

import com.example.ciuban_babatinca_pos.domain.Modell;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;

public record AutoCreateCommand(
        @NotBlank
        String kennzeichen,
        @NotBlank
        String farbe,
        Integer vorbesitzer,
        @NotNull
        Modell modell,
        Long kaeuferId
) {}
