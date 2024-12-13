package com.example.ciuban_babatinca_pos.persistence;

import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.MitarbeiterTyp;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class MitarbeiterRepositoryTest {

    private @Autowired MitarbeiterRepository repository;
    private String vorname;
    private String nachname;
    private Telefonnummer telefonnummer;
    private Email email;
    private MitarbeiterTyp mitarbeiterTyp;
    private Mitarbeiter mitarbeiter;


    @BeforeEach
    void setUp() {
        vorname = "Alban";
        nachname = "Babatinca";
        telefonnummer = new Telefonnummer("+430123456789");
        email = new Email("alban@gmail.com");
        mitarbeiterTyp = MitarbeiterTyp.MANAGER;
        mitarbeiter = new Mitarbeiter(vorname, nachname, telefonnummer, email, mitarbeiterTyp);
    }

    @Test
    void can_save_mitarbeiter() {
        assertThat(repository.saveAndFlush(mitarbeiter).getId()).isNotNull();
    }
}