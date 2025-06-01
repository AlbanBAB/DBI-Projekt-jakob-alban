package com.example.ciuban_babatinca_pos.presentation.www.forms;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateVertragForm {
    @NotNull(message = "Auto muss ausgewählt werden")
    @Positive(message = "Auto ID muss positiv sein")
    private Long autoId;

    @NotNull(message = "Käufer muss ausgewählt werden")
    @Positive(message = "Käufer ID muss positiv sein")
    private Long kaeuferId;

    @NotNull(message = "Verkäufer muss ausgewählt werden")
    @Positive(message = "Verkäufer ID muss positiv sein")
    private Long verkaeuferId;
}
