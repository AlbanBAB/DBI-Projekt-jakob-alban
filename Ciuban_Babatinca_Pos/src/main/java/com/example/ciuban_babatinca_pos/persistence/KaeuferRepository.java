package com.example.ciuban_babatinca_pos.persistence;

import com.example.ciuban_babatinca_pos.domain.Auto;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Person;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KaeuferRepository extends JpaRepository<Kaeufer, Person.PersonId> {
}
