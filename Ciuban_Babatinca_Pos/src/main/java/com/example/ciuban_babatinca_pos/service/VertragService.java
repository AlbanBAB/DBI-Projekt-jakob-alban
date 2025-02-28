package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.Auto;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.Vertrag;
import com.example.ciuban_babatinca_pos.persistence.VertragRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Service
@Transactional(readOnly = true)
public class VertragService {
    private final VertragRepository vertragRepository;

    public Vertrag createVertrag(Auto auto, Kaeufer kaeufer, Mitarbeiter verkaeufer) {
        Vertrag vertrag = new Vertrag();
        vertrag.setAuto(auto);
        vertrag.setKaeufer(kaeufer);
        vertrag.setVerkaeufer(verkaeufer);

        try{
            return vertragRepository.save(vertrag);
        } catch(Exception e){
            throw new ServiceException("Fehler beim Speichern des Vertrages", e);
        }
    }
}
