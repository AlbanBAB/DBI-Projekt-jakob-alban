package com.example.ciuban_babatinca_pos.domain;


import java.util.Objects;

// RichType
public record Telefonnummer(String value) {

public Telefonnummer{
    Objects.requireNonNull(value);
}
}
