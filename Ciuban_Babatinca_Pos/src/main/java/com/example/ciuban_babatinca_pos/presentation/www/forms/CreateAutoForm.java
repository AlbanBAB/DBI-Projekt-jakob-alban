package com.example.ciuban_babatinca_pos.presentation.www.forms;

import com.example.ciuban_babatinca_pos.domain.Getriebe;
import com.example.ciuban_babatinca_pos.domain.Karosserie;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateAutoForm {

    @NotBlank
    private String kennzeichen;

    @NotBlank
    private String farbe;

    @NotNull
    private Integer vorbesitzer;

    @NotNull
    private Long besitzerId;

    // Modell-Felder
    @NotBlank
    private String marke;

    @NotBlank
    private String modell;

    @NotNull
    private Integer leistung;

    @NotNull
    private Integer sitze;

    @NotNull
    private Karosserie karosserie;

    @NotNull
    private Getriebe getriebe;


}
