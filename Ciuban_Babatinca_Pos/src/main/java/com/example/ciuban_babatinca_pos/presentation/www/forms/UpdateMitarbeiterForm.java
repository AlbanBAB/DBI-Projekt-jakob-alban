// File: src/main/java/com/example/ciuban_babatinca_pos/presentation/www/forms/UpdateMitarbeiterForm.java
package com.example.ciuban_babatinca_pos.presentation.www.forms;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateMitarbeiterForm {
    @NotNull
    private Long id;

    @NotBlank
    private String telefonnummer;

    @NotBlank
    @Email
    private String email;
}
