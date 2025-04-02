package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.PersonCommands.*;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import com.example.ciuban_babatinca_pos.persistence.PersonRepository;
import com.example.ciuban_babatinca_pos.foundation.JavaTimeFactory;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonServiceTest {

    private @Mock PersonRepository personRepository;
    private @Mock ApiKeyService apiKeyService;
    private PersonService personService;

    @BeforeEach
    void setUp() {
        personService = new PersonService(personRepository, apiKeyService);
    }

    @Test
    void can_create_person() {
        var command = new PersonCreateCommand("Alban", "Babatinca", LocalDate.of(1990, 1, 1), new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), null);
        var person = new Person(command.vorname(), command.nachname(), command.geb(), command.tel(), command.email());

        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("validApiKey"));
        when(personRepository.save(any(Person.class))).thenReturn(person);

        var result = personService.createPerson("validApiKey", command);

        assertThat(result).isNotNull();
        assertThat(result.getVorname()).isEqualTo(command.vorname());
        assertThat(result.getNachname()).isEqualTo(command.nachname());
    }

    @Test
    void createPerson_should_throw_SecurityException_when_apiKey_invalid() {
        var command = new PersonCreateCommand("Alban", "Babatinca", LocalDate.of(1990, 1, 1), new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), null);

        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> personService.createPerson("invalidApiKey", command));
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
    void can_update_person_email() {
        var command = new PersonUpdateEmailCommand(1L, new Email("neueemail@gmail.com"));
        var person = new Person();
        when(personRepository.findById(any())).thenReturn(Optional.of(person));
        when(personRepository.save(any(Person.class))).thenReturn(person);

        var result = personService.updatePersonEmail("validApiKey", command);

        assertThat(result.getEmail()).isEqualTo(command.email());
    }

    @Test
    void updatePersonEmail_should_throw_ServiceException_when_not_found() {
        var command = new PersonUpdateEmailCommand(1L, new Email("neueemail@gmail.com"));
        when(personRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> personService.updatePersonEmail("validApiKey", command));
    }

    @Test
    void updatePersonEmail_should_throw_SecurityException_when_apiKey_invalid() {
        var command = new PersonUpdateEmailCommand(1L, new Email("neueemail@gmail.com"));
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> personService.updatePersonEmail("invalidApiKey", command));
    }

    @Test
    void can_update_person_telefonnummer() {
        var command = new PersonUpdateTelCommand(1L, new Telefonnummer("+430123456789"));
        var person = new Person();
        when(personRepository.findById(any())).thenReturn(Optional.of(person));
        when(personRepository.save(any(Person.class))).thenReturn(person);

        var result = personService.updatePersonTel("validApiKey", command);

        assertThat(result.getTelefonnummer()).isEqualTo(command.tel());
    }

    @Test
    void updatePersonTel_should_throw_ServiceException_when_not_found() {
        var command = new PersonUpdateTelCommand(1L, new Telefonnummer("+430123456789"));
        when(personRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> personService.updatePersonTel("validApiKey", command));
    }

    @Test
    void updatePersonTel_should_throw_SecurityException_when_apiKey_invalid() {
        var command = new PersonUpdateTelCommand(1L, new Telefonnummer("+430123456789"));
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> personService.updatePersonTel("invalidApiKey", command));
    }

    @Test
    void deletePerson_should_throw_ServiceException_when_not_found() {
        when(personRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(ServiceException.class, () -> personService.deletePerson("validApiKey", 1L));
    }

    @Test
    void deletePerson_should_throw_SecurityException_when_apiKey_invalid() {
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> personService.deletePerson("invalidApiKey", 1L));
    }

    @Test
    void can_delete_person() {
        var person = new Person();
        when(personRepository.findById(any())).thenReturn(Optional.of(person));
        doNothing().when(personRepository).delete(any(Person.class));

        personService.deletePerson("validApiKey", 1L);

        verify(personRepository, times(1)).delete(person);
    }
}
