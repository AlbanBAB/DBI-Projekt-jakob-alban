// File: src/main/java/com/example/ciuban_babatinca_pos/presentation/www/forms/UpdateKaeuferForm.java
package com.example.ciuban_babatinca_pos.presentation.www.forms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateKaeuferForm {
    @NotNull
    private Long id;

    @NotBlank
    private String strasse;

    @NotBlank
    private String hausnummer;

    @NotBlank
    private String plz;

    @NotBlank
    private String ort;
}
