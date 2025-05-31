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

    @NotBlank
    private String vorname;

    @NotBlank
    private String nachname;

    @NotBlank
    private String strasse;

    @NotBlank
    private String hausnummer;

    @NotBlank
    private String plz;

    @NotBlank
    private String ort;

    @NotBlank
    private String telefonnummer;


    private String email;


}
