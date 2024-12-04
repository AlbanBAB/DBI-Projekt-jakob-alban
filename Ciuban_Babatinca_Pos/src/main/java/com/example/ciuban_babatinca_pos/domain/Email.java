package com.example.ciuban_babatinca_pos.domain;

import java.util.Objects;

public record Email (String value){
    public Email{
        Objects.requireNonNull(value);
    }

}
