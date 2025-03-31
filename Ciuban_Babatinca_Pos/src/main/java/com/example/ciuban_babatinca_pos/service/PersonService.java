package com.example.ciuban_babatinca_pos.service;


import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Garage;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import com.example.ciuban_babatinca_pos.foundation.JavaTimeFactory;
import com.example.ciuban_babatinca_pos.persistence.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Service
@Transactional(readOnly = true)
public class PersonService {
    private final PersonRepository personRepository;
    private final JavaTimeFactory javaTimeFactory;

    @Transactional
    public Person createPerson(String vorname, String nachname, LocalDate geb, Telefonnummer tel, Email email){
        Person person = new Person();
        person.setVorname(vorname);
        person.setNachname(nachname);
        person.setGeburtsdatum(javaTimeFactory.getFutureDate(2));
        person.setTelefonnummer(tel);
        person.setEmail(email);

        try{
            return personRepository.save(person);
        } catch(Exception e){
            throw new ServiceException("Fehler beim Speichern der Person", e);
        }
    }

    public List<Person> getAll() {
        return personRepository.findAll();
    }

    public Optional<Person> getPerson(Long personId) {
        return personRepository.findById(new Person.PersonId(personId));
    }

    public Person updatePersonemail(Long personId, Email email) {
        Optional<Person> opperson = personRepository.findById(new Person.PersonId(personId));
        if(opperson.isPresent()){
            Person person = opperson.get();
            person.setEmail(email);
            return personRepository.save(person);
        }else {
            throw new ServiceException("Fehler beim Speichern der Person");
        }
    }

    public Person updatePersonTel(Long personId, Telefonnummer tel) {
        Optional<Person> opperson = personRepository.findById(new Person.PersonId(personId));
        if(opperson.isPresent()){
            Person person = opperson.get();
            person.setTelefonnummer(tel);
            return personRepository.save(person);
        }else {
            throw new ServiceException("Fehler beim Speichern der Person");
        }
    }

    public void deletePerson(Long personId) {
        Optional<Person> opperson = personRepository.findById(new Person.PersonId(personId));
        if(opperson.isPresent()){
            personRepository.delete(opperson.get());
        }else
        {
            throw new ServiceException("Fehler beim Speichern der Person");
        }
    }
}
