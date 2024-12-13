package com.example.ciuban_babatinca_pos.persistence;

import com.example.ciuban_babatinca_pos.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class VertragRepositoryTest {

    private @Autowired VertragRepository repository;
    private Auto auto;
    private Kaeufer kaeufer;
    private Mitarbeiter verkaeufer;
    private Vertrag vertrag;

    @BeforeEach
    void setUp() {
        Modell modell = new Modell("VW","POLO",200,5, Karosserie.SUV,Getriebe.AUTOMATIK);
        Kaeufer kaeufer1 = new Kaeufer("alban","babatinca",new Telefonnummer("+430123456789"),new Email("alban@dsds.at"),new Adresse("Wien","1000","Waltenhofengasse","5"));
        auto = Auto.builder().kennzeichen(new Kennzeichen("W28392"))
                .garantie(LocalDate.of(1990, 1, 1))
                .farbe("Rot")
                .vorbesitzer(2)
                .modell(modell)
                .besitzer(kaeufer1).build();

        kaeufer= auto.getBesitzer();
        verkaeufer = new Mitarbeiter("alban","babatinca",new Telefonnummer("+430123456789"),new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        vertrag = Vertrag.builder()
                .auto(auto)
                .kaeufer(kaeufer)
                .verkaeufer(verkaeufer)
                .build();
    }

    @Test
    void can_save_vertrag(){
        assertThat(repository.saveAndFlush(vertrag).getId()).isNotNull();
    }

}