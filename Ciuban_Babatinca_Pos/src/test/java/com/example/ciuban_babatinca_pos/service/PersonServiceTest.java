package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import com.example.ciuban_babatinca_pos.foundation.JavaTimeFactory;
import com.example.ciuban_babatinca_pos.persistence.PersonRepository;
import org.hibernate.service.spi.ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assumptions.assumeThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class PersonServiceTest {

    private @Mock PersonRepository personRepository;
    private @Mock JavaTimeFactory javaTimeFactory;
    private PersonService personService;

    @BeforeEach
    void setUp() {
        assumeThat(personRepository).isNotNull();
        assumeThat(javaTimeFactory).isNotNull();
        personService = new PersonService(personRepository, javaTimeFactory);
    }

    @Test
    void can_create_person(){
        var vorname = "Alban";
        var nachname = "Babatinca";
        var geburtsdatum = LocalDate.of(1990, 1, 1);
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("alban@spnegergasse.at");
        var person = new Person(vorname, nachname, geburtsdatum,telefonnummer, email);

        when(javaTimeFactory.getFutureDate(2)).thenReturn(geburtsdatum);
        when(personRepository.save(any(Person.class))).thenReturn(person);

        var result = personService.createPerson(vorname, nachname, geburtsdatum, telefonnummer, email);

        assertThat(result).isNotNull();
        assertThat(result.getVorname()).isEqualTo(vorname);
        assertThat(result.getNachname()).isEqualTo(nachname);
        assertThat(result.getGeburtsdatum()).isEqualTo(geburtsdatum);
        assertThat(result.getTelefonnummer()).isEqualTo(telefonnummer);
        assertThat(result.getEmail()).isEqualTo(email);
    }

    @Test
    void createPerson_should_throw_ServiceException_when_save_fails() {
        var vorname = "Alban";
        var nachname = "Babatinca";
        var geburtsdatum = LocalDate.of(1990, 1, 1);
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("alban@spnegergasse.at");

        when(javaTimeFactory.getFutureDate(2)).thenReturn(geburtsdatum);
        when(personRepository.save(any(Person.class))).thenThrow(new RuntimeException("Fehler beim Speichern"));

        assertThrows(ServiceException.class, () -> {
            personService.createPerson(vorname, nachname, geburtsdatum, telefonnummer, email);
        });
    }

    @Test
    void can_get_all_persons() {
        var person1 = new Person();
        var person2 = new Person();
        when(personRepository.findAll()).thenReturn(List.of(person1, person2));

        var result = personService.getAll();

        assertThat(result).hasSize(2).contains(person1, person2);
    }

    @Test
    void can_get_person_by_id() {
        var person = new Person();
        when(personRepository.findById(any())).thenReturn(Optional.of(person));

        var result = personService.getPerson(1L);

        assertThat(result).isPresent().contains(person);
    }

    @Test
    void getPerson_should_return_empty_when_not_found() {
        when(personRepository.findById(any())).thenReturn(Optional.empty());

        var result = personService.getPerson(1L);

        assertThat(result).isNotPresent();
    }

    @Test
    void can_update_person_email() {
        var person = new Person();
        var email = new Email("neueemail@gmail.com");
        when(personRepository.findById(any())).thenReturn(Optional.of(person));
        when(personRepository.save(any(Person.class))).thenReturn(person);

        var result = personService.updatePersonemail(1L, email);

        assertThat(result.getEmail()).isEqualTo(email);
    }

    @Test
    void updatePersonemail_should_throw_ServiceException_when_not_found() {
        when(personRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> {
            personService.updatePersonemail(1L, new Email("neueemail@gmail.com"));
        });
    }

    @Test
    void can_update_person_telefonnummer() {
        var person = new Person();
        var telefonnummer = new Telefonnummer("+430123456789");
        when(personRepository.findById(any())).thenReturn(Optional.of(person));
        when(personRepository.save(any(Person.class))).thenReturn(person);

        var result = personService.updatePersonTel(1L, telefonnummer);

        assertThat(result.getTelefonnummer()).isEqualTo(telefonnummer);
    }

    @Test
    void updatePersontelefonnummer_should_throw_ServiceException_when_not_found() {
        when(personRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> {
            personService.updatePersonTel(1L, new Telefonnummer("+430123456789"));
        });
    }


    @Test
    void can_delete_person() {
        var person = new Person();
        when(personRepository.findById(any())).thenReturn(Optional.of(person));
        doNothing().when(personRepository).delete(any(Person.class));

        personService.deletePerson(1L);

        verify(personRepository, times(1)).delete(person);
    }

    @Test
    void deletePerson_should_throw_ServiceException_when_not_found() {
        when(personRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> {
            personService.deletePerson(1L);
        });
    }

}