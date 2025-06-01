// File: src/main/java/com/example/ciuban_babatinca_pos/presentation/www/forms/UpdateVertragForm.java
package com.example.ciuban_babatinca_pos.presentation.www.forms;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateVertragForm {
    @NotNull
    private Long id;

    @NotNull
    @Positive(message = "Auto ID muss positiv sein")
    private Long autoId;

    @NotNull
    @Positive(message = "Käufer ID muss positiv sein")
    private Long kaeuferId;
}
