package com.example.ciuban_babatinca_pos.persistence;

import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
@DataJpaTest
class KaeuferRepositoryTest {

    private @Autowired KaeuferRepository repository;
    private String vorname;
    private String nachname;
    private Telefonnummer telefonnummer;
    private Email email;
    private Adresse adresse;
    private Kaeufer kaeufer;


    @BeforeEach
    void setUp() {
        vorname = "alban";
        nachname = "ciuban";
        telefonnummer = new Telefonnummer("+430123456789");
        email = new Email("alban@gmail.com");
        adresse = new Adresse("Wien","1000","Waltenhofengasse","5");
        kaeufer = new Kaeufer(vorname, nachname, telefonnummer, email, adresse);

    }

    @Test
    void can_save_kaeufer() {
        assertThat(repository.saveAndFlush(kaeufer).getId()).isNotNull();
    }

}