package com.example.ciuban_babatinca_pos.presentation.www.forms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class CreateGarageForm {

    @NotBlank
    private String bezeichnung;

    @NotNull
    private Integer plaetze;

    @NotBlank
    private String strasse;

    @NotBlank
    private String hausnummer;

    @NotBlank
    private String plz;

    @NotBlank
    private String ort;

    @NotNull
    private Long aufsichtId;
}