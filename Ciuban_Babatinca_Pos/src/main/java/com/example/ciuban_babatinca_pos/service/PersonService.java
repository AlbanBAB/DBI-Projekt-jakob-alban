package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferUpdateTelCommand;
import com.example.ciuban_babatinca_pos.commands.PersonCommands.*;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.persistence.PersonRepository;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Service
@Transactional(readOnly = true)
public class PersonService {
    private final PersonRepository personRepository;
    private final ApiKeyService apiKeyService;

    @Transactional
    public Person createPerson(String apiKey, PersonCreateCommand command) {
        validateApiKey(apiKey);

        try {
            Person person = new Person(
                    command.vorname(),
                    command.nachname(),
                    command.geb(),
                    command.tel(),
                    command.email()
            );
            return personRepository.save(person);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern der Person", e);
        }
    }

    public List<Person> getAll() {
        return personRepository.findAll();
    }

    public Optional<Person> getPerson(Long personId) {
        return Optional.ofNullable(personRepository.findById(new Person.PersonId(personId))
                .orElseThrow(() -> new EntityNotFoundException("Person mit ID " + personId + " nicht gefunden")));
    }

    @Transactional
    public Person updatePersonEmail(String apiKey, PersonUpdateEmailCommand command) {
        validateApiKey(apiKey);

        Person person = personRepository.findById(new Person.PersonId(command.personId()))
                .orElseThrow(() -> new EntityNotFoundException("Person mit ID " + command.personId() + " nicht gefunden"));

        person.setEmail(command.email());
        return personRepository.save(person);
    }

    @Transactional
    public Person updatePersonTel(String apiKey, PersonUpdateTelCommand command) {
        validateApiKey(apiKey);

        Person person = personRepository.findById(new Person.PersonId(command.personId()))
                .orElseThrow(() -> new EntityNotFoundException("Person mit ID " + command.personId() + " nicht gefunden"));

        person.setTelefonnummer(command.tel());
        return personRepository.save(person);
    }

    @Transactional
    public void deletePerson(String apiKey, Long personId) {
        validateApiKey(apiKey);

        Person person = personRepository.findById(new Person.PersonId(personId))
                .orElseThrow(() -> new EntityNotFoundException("Person mit ID " + personId + " nicht gefunden"));

        try {
            personRepository.delete(person);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Löschen des Person", e);
        }
    }

    private void validateApiKey(String apiKey) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }
    }
}
