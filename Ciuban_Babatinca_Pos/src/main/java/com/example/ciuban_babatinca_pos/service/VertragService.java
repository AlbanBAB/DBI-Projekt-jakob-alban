package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.persistence.AutoRepository;
import com.example.ciuban_babatinca_pos.persistence.KaeuferRepository;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
import com.example.ciuban_babatinca_pos.persistence.VertragRepository;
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
public class VertragService {
    private final VertragRepository vertragRepository;
    private final MitarbeiterRepository mitarbeiterRepository;
    private final KaeuferRepository kaeuferRepository;
    private final AutoRepository autoRepository;

    @Transactional
    public Vertrag createVertrag(Long autoId, Long kaeuferId, Long mitarbeiterId) {
        Vertrag vertrag = new Vertrag();


        Auto auto = autoRepository.findById(new Auto.AutoId(autoId))
                .orElseThrow(() -> new EntityNotFoundException("Auto not found"));
        vertrag.setAuto(auto);

        Kaeufer kaeufer = kaeuferRepository.findById(new Person.PersonId(kaeuferId))
                .orElseThrow(() -> new EntityNotFoundException("Kaeufer not found"));
        vertrag.setKaeufer(kaeufer);

        Mitarbeiter mitarbeiter = mitarbeiterRepository.findById(new Person.PersonId(mitarbeiterId))
                .orElseThrow(() -> new EntityNotFoundException("Mitarbeiter not found"));
        vertrag.setVerkaeufer(mitarbeiter);

        try{
            return vertragRepository.save(vertrag);
        } catch(Exception e){
            throw new ServiceException("Fehler beim Speichern des Vertrages", e);
        }
    }

    public List<Vertrag> getAll() {
        return vertragRepository.findAll();
    }

    public Optional<Vertrag> getVertrag(Long vertragId) {
        return vertragRepository.findById(new Vertrag.VertragId(vertragId));
    }


    public Vertrag updateVertragkauefer(Long vertragId, Long kaeuferId) {
        Optional<Vertrag> opvertrag = vertragRepository.findById(new Vertrag.VertragId(vertragId));
        if (opvertrag.isPresent()) {
            Vertrag vertrag = opvertrag.get();
            Kaeufer kaeufer = kaeuferRepository.findById(new Person.PersonId(kaeuferId))
                    .orElseThrow(() -> new EntityNotFoundException("Kaeufer not found"));
            vertrag.setKaeufer(kaeufer);
            return vertragRepository.save(vertrag);
        }else{
            throw new ServiceException("Vertrag nicht gefunden");
        }
    }

    public Vertrag updateVertragAuto(Long vertragId, Long autoId) {
        Optional<Vertrag> opvertrag = vertragRepository.findById(new Vertrag.VertragId(vertragId));
        if (opvertrag.isPresent()) {
            Vertrag vertrag = opvertrag.get();
            Auto auto = autoRepository.findById(new Auto.AutoId(autoId))
                    .orElseThrow(() -> new EntityNotFoundException("Kaeufer not found"));
            vertrag.setAuto(auto);
            return vertragRepository.save(vertrag);
        }else{
            throw new ServiceException("Vertrag nicht gefunden");
        }
    }


    public void deleteVertrag(Long vertragId) {
        Optional<Vertrag> opvertrag = vertragRepository.findById(new Vertrag.VertragId(vertragId));
        if(opvertrag.isPresent()) {
            vertragRepository.delete(opvertrag.get());
        }else {
            throw new ServiceException("Vertrag nicht gefunden");
        }
    }
}
