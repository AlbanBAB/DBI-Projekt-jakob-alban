package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.PersonCommands.*;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.persistence.PersonRepository;
import com.example.ciuban_babatinca_pos.foundation.JavaTimeFactory;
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
    private final JavaTimeFactory javaTimeFactory;

    @Transactional
    public Person createPerson(PersonCreateCommand command) {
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
    public Person updatePersonEmail(PersonUpdateEmailCommand command) {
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
    public Person updatePersonTel(PersonUpdateTelCommand command) {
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
    public void deletePerson(Long personId) {
        Optional<Person> opperson = personRepository.findById(new Person.PersonId(personId));
        if (opperson.isPresent()) {
            personRepository.delete(opperson.get());
        } else {
            throw new ServiceException("Person nicht gefunden");
        }
    }
}