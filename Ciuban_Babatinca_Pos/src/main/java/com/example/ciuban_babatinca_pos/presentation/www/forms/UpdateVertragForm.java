// File: src/main/java/com/example/ciuban_babatinca_pos/presentation/www/forms/UpdateVertragForm.java
package com.example.ciuban_babatinca_pos.presentation.www.forms;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateVertragForm {
    @NotNull
    private Long id;

    @NotNull
    private Long autoId;

    @NotNull
    private Long kaeuferId;
}
