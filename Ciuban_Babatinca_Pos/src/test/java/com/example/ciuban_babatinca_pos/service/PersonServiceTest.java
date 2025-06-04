package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferUpdateTelCommand;
import com.example.ciuban_babatinca_pos.commands.PersonCommands.*;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.persistence.PersonRepository;
import com.example.ciuban_babatinca_pos.foundation.JavaTimeFactory;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import jakarta.persistence.EntityNotFoundException;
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
    private MeterRegistry meterRegistry;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        personService = new PersonService(personRepository, apiKeyService,meterRegistry);
    }

    @Test
    void can_create_person() {
        var command = new PersonCreateCommand("Alban", "Babatinca", LocalDate.of(1990, 1, 1), new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"));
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
        var command = new PersonCreateCommand("Alban", "Babatinca", LocalDate.of(1990, 1, 1), new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"));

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
        String apiKey = "validApiKey";
        var command = new PersonUpdateEmailCommand(1L, new Email("neueemail@gmail.com"));
        var person = new Person();

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(personRepository.findById(any())).thenReturn(Optional.of(person));
        when(personRepository.save(any(Person.class))).thenReturn(person);

        var result = personService.updatePersonEmail(apiKey, command);

        assertThat(result.getEmail()).isEqualTo(command.email());
    }


    @Test
    void updatePersonEmail_should_throw_SecurityException_when_apiKey_invalid() {
        var command = new PersonUpdateEmailCommand(1L, new Email("neueemail@gmail.com"));
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> personService.updatePersonEmail("invalidApiKey", command));
    }

    @Test
    void can_update_person_tel() {
        String apiKey = "validApiKey";
        var command = new PersonUpdateTelCommand(1L, new Telefonnummer("+430123456789"));
        var person = new Person();

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(personRepository.findById(any())).thenReturn(Optional.of(person));
        when(personRepository.save(any(Person.class))).thenReturn(person);

        var result = personService.updatePersonTel(apiKey, command);

        assertThat(result.getTelefonnummer()).isEqualTo(command.tel());
    }


    @Test
    void updatePersonEmail_should_throw_EntityNotFoundException_when_not_found() {
        String apiKey = "validApiKey";
        var command = new PersonUpdateEmailCommand(1L, new Email("neueemail@gmail.com"));

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(personRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> personService.updatePersonEmail(apiKey, command));
    }


    @Test
    void updatePersonTel_should_throw_SecurityException_when_apiKey_invalid() {
        var command = new PersonUpdateTelCommand(1L, new Telefonnummer("+430123456789"));
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> personService.updatePersonTel("invalidApiKey", command));
    }

    @Test
    void deletePerson_should_throw_EntityNotFoundException_when_not_found() {
        String apiKey = "validApiKey";
        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(personRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> personService.deletePerson(apiKey, 1L));
    }


    @Test
    void deletePerson_should_throw_SecurityException_when_apiKey_invalid() {
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> personService.deletePerson("invalidApiKey", 1L));
    }

    @Test
    void can_delete_person() {
        String apiKey = "validApiKey";
        var person = new Person();

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(personRepository.findById(any())).thenReturn(Optional.of(person));
        doNothing().when(personRepository).delete(any(Person.class));

        personService.deletePerson(apiKey, 1L);

        verify(personRepository, times(1)).delete(person);
    }

    @Test
    void can_get_person_by_id() {
        var person = new Person();
        when(personRepository.findById(any())).thenReturn(Optional.of(person));

        var result = personService.getPerson(1L);

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(person);
    }

    @Test
    void getPerson_should_throw_EntityNotFoundException_when_person_not_found() {
        when(personRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> personService.getPerson(1L));
    }
}
