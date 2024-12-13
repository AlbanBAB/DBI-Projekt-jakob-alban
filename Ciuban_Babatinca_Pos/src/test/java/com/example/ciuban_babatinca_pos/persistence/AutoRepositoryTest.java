package com.example.ciuban_babatinca_pos.persistence;

import com.example.ciuban_babatinca_pos.domain.*;
import jakarta.persistence.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
@DataJpaTest
class AutoRepositoryTest {

    private @Autowired AutoRepository repository;
    private Kennzeichen kennzeichen;
    private LocalDate garantie;
    private String farbe;
    private int vorbesitzer;
    private Modell modell;
    public Kaeufer besitzer;
    public Auto auto;

    @BeforeEach
    void setup(){
      kennzeichen = new Kennzeichen("W123455");
      garantie = LocalDate.of(1990, 1, 1);
      farbe = "Rot";
      vorbesitzer = 0;
      modell = new Modell("VW","Polo",150,5,Karosserie.SUV,Getriebe.AUTOMATIK);
      besitzer= new Kaeufer("David","Ciuban",new Telefonnummer("+430123456789"),new Email("david@gmail.at"), new Adresse("Wien","1100","spengergasse","5"));
      auto = Auto.builder().kennzeichen(kennzeichen)
              .garantie(garantie)
              .farbe(farbe)
              .vorbesitzer(vorbesitzer)
              .modell(modell)
              .besitzer(besitzer).build();
    }
    @Test
    void can_save_auto() {
        assertThat(repository.saveAndFlush(auto).getAutoId()).isNotNull();
    }


}