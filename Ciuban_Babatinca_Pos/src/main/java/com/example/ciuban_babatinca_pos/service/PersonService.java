package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.PersonCommands.*;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.persistence.PersonRepository;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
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
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }

        Person person = new Person(
                command.vorname(),
                command.nachname(),
                command.geb(),
                command.tel(),
                command.email()
        );

        try {
            return personRepository.save(person);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern der Person", e);
        }
    }

    public List<Person> getAll() {
        return personRepository.findAll();
    }

    public Optional<Person> getPerson(Long personId) {
        return personRepository.findById(new Person.PersonId(personId));
    }

    @Transactional
    public Person updatePersonEmail(String apiKey, PersonUpdateEmailCommand command) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }

        Optional<Person> opperson = getPerson(command.personId());
        if (opperson.isPresent()) {
            Person person = opperson.get();
            person.setEmail(command.email());
            return personRepository.save(person);
        } else {
            throw new ServiceException("Person nicht gefunden");
        }
    }

    @Transactional
    public Person updatePersonTel(String apiKey, PersonUpdateTelCommand command) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }

        Optional<Person> opperson = getPerson(command.personId());
        if (opperson.isPresent()) {
            Person person = opperson.get();
            person.setTelefonnummer(command.tel());
            return personRepository.save(person);
        } else {
            throw new ServiceException("Person nicht gefunden");
        }
    }

    @Transactional
    public void deletePerson(String apiKey, Long personId) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }

        Optional<Person> opperson = personRepository.findById(new Person.PersonId(personId));
        if (opperson.isPresent()) {
            personRepository.delete(opperson.get());
        } else {
            throw new ServiceException("Person nicht gefunden");
        }
    }
}
