package com.example.ciuban_babatinca_pos.persistence;

import com.example.ciuban_babatinca_pos.domain.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface PersonRepository extends JpaRepository<Person, Person.PersonId> {

    Optional<Person> findByNachnameIgnoreCase(String name);

    Optional<Person> findById(Person.PersonId personId);
}
