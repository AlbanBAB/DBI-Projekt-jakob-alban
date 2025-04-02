package com.example.ciuban_babatinca_pos.persistence;

import com.example.ciuban_babatinca_pos.domain.Auto;
import com.example.ciuban_babatinca_pos.domain.Vertrag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VertragRepository extends JpaRepository<Vertrag, Vertrag.VertragId> {
    Optional<Vertrag> findById(Vertrag.VertragId vertragId);
}
