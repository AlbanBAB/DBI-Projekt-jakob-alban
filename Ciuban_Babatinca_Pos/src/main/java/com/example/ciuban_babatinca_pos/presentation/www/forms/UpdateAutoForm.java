// File: src/main/java/com/example/ciuban_babatinca_pos/presentation/www/forms/UpdateAutoForm.java
package com.example.ciuban_babatinca_pos.presentation.www.forms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAutoForm {
    @NotNull
    private Long id;

    @NotBlank
    private String farbe;

    @NotNull
    private Integer vorbesitzer;
}
