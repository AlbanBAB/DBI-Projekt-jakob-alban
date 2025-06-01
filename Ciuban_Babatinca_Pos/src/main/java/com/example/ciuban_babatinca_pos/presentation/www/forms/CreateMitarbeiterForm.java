package com.example.ciuban_babatinca_pos.presentation.www.forms;

import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.MitarbeiterTyp;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateMitarbeiterForm {
    @NotBlank
    private String vorname;

    @NotBlank
    private String nachname;

    @NotBlank
    private String telefonnummer;


    private String email;

    @NotNull
    private MitarbeiterTyp typ;

    public Telefonnummer getTelefonnummer() {
        return telefonnummer == null ? null : new Telefonnummer(telefonnummer);
    }

    public Email getEmail() {
        return email == null ? null : new Email(email);
    }
}
