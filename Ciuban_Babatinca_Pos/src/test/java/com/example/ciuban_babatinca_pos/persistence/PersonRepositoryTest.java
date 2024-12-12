package com.example.ciuban_babatinca_pos.persistence;

import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import static org.assertj.core.api.Assertions.assertThat;

import javax.swing.text.html.Option;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class PersonRepositoryTest {

    private @Autowired PersonRepository repository;
     private String vorname;
     private String nachname;
     private LocalDate geburtsdatum;
     private Telefonnummer telefonnummer;
     private Email email;
     private Person person;

     @BeforeEach

         void setup(){
             vorname = "Klaus";
             nachname = "Unger";
             geburtsdatum = LocalDate.of(1990, 1, 1);
             telefonnummer = new Telefonnummer("+430123456789");
             email = new Email("klaus@gmail.com");
             person = Person.builder().
                     vorname(vorname)
                     .nachname(nachname)
                     .telefonnummer(telefonnummer)
                     .email(email)
                     .build();

     }
    @Test
    void can_save_person() {
       assertThat(repository.saveAndFlush(person).getId()).isNotNull();
    }

    @Test
    void can_find_person_by_name() {
         // arrange
         var saved = repository.saveAndFlush(person);

       // act
        var read = repository.findByNachnameIgnoreCase(nachname);

        //assert
        assertThat(read).isNotEmpty();
        assertThat(read.get().getNachname()).isEqualTo(nachname);

    }
}