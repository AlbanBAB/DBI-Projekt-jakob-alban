package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferUpdateTelCommand;
import com.example.ciuban_babatinca_pos.commands.PersonCommands.*;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.persistence.AutoRepository;
import com.example.ciuban_babatinca_pos.persistence.PersonRepository;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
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
    private final MeterRegistry meterRegistry;

    @Transactional
    public Person createPerson(String apiKey, PersonCreateCommand command) {
        validateApiKey(apiKey);

        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            Person person = new Person(
                    command.vorname(),
                    command.nachname(),
                    command.geb(),
                    command.tel(),
                    command.email()
            );
            Person savedPerson = personRepository.save(person);
            meterRegistry.counter("person.created.count").increment();
            sample.stop(meterRegistry.timer("person.create.timer"));
            return savedPerson;
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern der Person", e);
        }
    }

    public List<Person> getAll() {
       Timer.Sample sample = Timer.start(meterRegistry);
       List<Person> persons = personRepository.findAll();
       sample.stop(meterRegistry.timer("person.getAll.timer"));
         return persons;
    }

    public Optional<Person> getPerson(Long personId) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            Optional<Person> person= Optional.ofNullable(personRepository.findById(new Person.PersonId(personId))
                    .orElseThrow(() -> new EntityNotFoundException("Person mit ID " + personId + " nicht gefunden")));
            return person;
        }catch(Exception e){
            meterRegistry.counter("person.get.error.count").increment();
            throw e;
        }
    }

    @Transactional
    public Person updatePersonEmail(String apiKey, PersonUpdateEmailCommand command) {
        validateApiKey(apiKey);
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            Person person = personRepository.findById(new Person.PersonId(command.personId()))
                    .orElseThrow(() -> new EntityNotFoundException("Person mit ID " + command.personId() + " nicht gefunden"));

            person.setEmail(command.email());
            Person savedPerson = personRepository.save(person);
            meterRegistry.counter("person.updated.email.count").increment();
            return savedPerson;
        }catch(Exception e){
            meterRegistry.counter("person.updated.error.count").increment();
            throw e;
        }
    }

    @Transactional
    public Person updatePersonTel(String apiKey, PersonUpdateTelCommand command) {
        validateApiKey(apiKey);
        Timer.Sample sample = Timer.start(meterRegistry);
        try{
        Person person = personRepository.findById(new Person.PersonId(command.personId()))
                .orElseThrow(() -> new EntityNotFoundException("Person mit ID " + command.personId() + " nicht gefunden"));

        person.setTelefonnummer(command.tel());
        Person savedPerson = personRepository.save(person);
        meterRegistry.counter("person.updated.tel.count").increment();
        return savedPerson;
    }catch(Exception e){
        meterRegistry.counter("person.updated.tel.error.count").increment();
        throw e;
        }
    }

    @Transactional
    public void deletePerson(String apiKey, Long personId) {
        validateApiKey(apiKey);
        Timer.Sample sample = Timer.start(meterRegistry);

        try{
        Person person = personRepository.findById(new Person.PersonId(personId))
                .orElseThrow(() -> new EntityNotFoundException("Person mit ID " + personId + " nicht gefunden"));


            personRepository.delete(person);
            meterRegistry.counter("person.deleted.count").increment();
        } catch (Exception e) {
          meterRegistry.counter("person.delete.error.count").increment();
          throw e;
        }
    }

    private void validateApiKey(String apiKey) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }
    }
}
