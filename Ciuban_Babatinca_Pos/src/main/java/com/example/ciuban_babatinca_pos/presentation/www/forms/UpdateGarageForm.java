// File: src/main/java/com/example/ciuban_babatinca_pos/presentation/www/forms/UpdateGarageForm.java
package com.example.ciuban_babatinca_pos.presentation.www.forms;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateGarageForm {
    @NotNull
    private Long id;

    @NotNull
    private Long aufsichtId;
}
