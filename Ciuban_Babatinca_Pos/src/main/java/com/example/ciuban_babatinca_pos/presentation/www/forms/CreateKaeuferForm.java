package com.example.ciuban_babatinca_pos.presentation.www.forms;

import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferCreateCommand;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class CreateKaeuferForm {

    @NotBlank(message = "Vorname darf nicht leer sein")
    private String vorname;

    @NotBlank(message = "Nachname darf nicht leer sein")
    private String nachname;

    @NotBlank(message = "Straße darf nicht leer sein")
    private String strasse;

    @NotBlank(message = "Hausnummer darf nicht leer sein")
    private String hausnummer;

    @NotBlank(message = "PLZ darf nicht leer sein")
    @Pattern(regexp = "\\d{4,5}", message = "PLZ muss 4-5 Ziffern enthalten")
    private String plz;

    @NotBlank(message = "Ort darf nicht leer sein")
    private String ort;

    @NotBlank(message = "Telefonnummer darf nicht leer sein")
    @Pattern(regexp = "\\+\\d{1,3}\\d{6,14}", message = "Telefonnummer muss im Format +[Ländercode][Nummer] sein")
    private String telefonnummer;

    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@(.+)$", message = "Ungültige E-Mail-Adresse")
    private String email;

    // Konvertierungsmethoden für den Controller
    public Telefonnummer createTelefonnummer() {
        return new Telefonnummer(telefonnummer);
    }

    public Email createEmail() {
        return email == null || email.isEmpty() ? null : new Email(email);
    }
}
