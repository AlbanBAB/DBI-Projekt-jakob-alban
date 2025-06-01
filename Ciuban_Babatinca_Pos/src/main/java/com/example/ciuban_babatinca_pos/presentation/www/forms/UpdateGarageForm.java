// File: src/main/java/com/example/ciuban_babatinca_pos/presentation/www/forms/UpdateGarageForm.java
package com.example.ciuban_babatinca_pos.presentation.www.forms;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateGarageForm {
    @NotNull
    private Long id;

    @NotNull
    @Positive(message = "Aufsicht ID muss positiv sein")
    private Long aufsichtId;
}
