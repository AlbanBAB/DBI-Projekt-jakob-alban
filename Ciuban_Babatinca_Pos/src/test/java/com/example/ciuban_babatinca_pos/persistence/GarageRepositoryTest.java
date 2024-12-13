package com.example.ciuban_babatinca_pos.persistence;

import com.example.ciuban_babatinca_pos.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
@DataJpaTest
class GarageRepositoryTest {

    private @Autowired GarageRepository repository;
    private String bezeichnung;
    private int plaetze;
    private Adresse adresse;
    private Mitarbeiter aufsicht;
    private Garage garage;

    @BeforeEach
    void setUp() {
        bezeichnung = "Bezeichnung";
        plaetze = 1;
        adresse = new Adresse("Wien","1000","Waltenhofengasse","5");
        aufsicht = new Mitarbeiter("alban","babatinca",new Telefonnummer("+430123456789"),new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        garage = Garage.builder()
                .bezeichnung(bezeichnung)
                .plaetze(plaetze)
                .adresse(adresse)
                .aufsicht(aufsicht)
                .build();
    }

    @Test
    void can_save_garage() {
        assertThat(repository.saveAndFlush(garage).getId()).isNotNull();
    }

}