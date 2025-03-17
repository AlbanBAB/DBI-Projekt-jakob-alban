package com.example.ciuban_babatinca_pos.persistence;

import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MitarbeiterRepository extends JpaRepository<Mitarbeiter, Person.PersonId> {
    Optional<Mitarbeiter> findById(Mitarbeiter.PersonId mitarbeiterId);
}
