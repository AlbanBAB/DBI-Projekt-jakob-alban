package com.example.ciuban_babatinca_pos.domain;


import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Data
@NoArgsConstructor
@Entity
@DiscriminatorValue("KAEUFER")
public class Kaeufer extends Person {

    @Embedded
    private Adresse adresse;

    public Kaeufer(String vorname, String nachname, Telefonnummer tel, Email email, Adresse adresse){
        this.vorname = vorname;
        this.nachname = nachname;
        this.telefonnummer = tel;
        this.email = email;
        this.adresse=adresse;
    }


}
