package com.example.ciuban_babatinca_pos.persistence;

import com.example.ciuban_babatinca_pos.domain.Auto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AutoRepository extends JpaRepository<Auto, Auto.AutoId> {
    Optional<Auto> findById(Auto.AutoId autoId);

}
