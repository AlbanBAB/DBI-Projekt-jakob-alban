package com.example.ciuban_babatinca_pos.presentation.www.forms;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateVertragForm {
    @NotNull
    private Long autoId;

    @NotNull
    private Long kaeuferId;

    @NotNull
    private Long verkaeuferId;
}
