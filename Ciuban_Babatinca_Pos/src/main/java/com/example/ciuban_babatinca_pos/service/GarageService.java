package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.domain.Garage;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.persistence.GarageRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Service
@Transactional(readOnly = true)
public class GarageService {
    private final GarageRepository garageRepository;

    @Transactional
    public Garage createGarage(String bezeichnung, int plaetze, Adresse adresse, Mitarbeiter aufsicht){
        Garage garage = new Garage();
        garage.setBezeichnung(bezeichnung);
        garage.setPlaetze(plaetze);
        garage.setAdresse(adresse);
        garage.setAufsicht(aufsicht);

        try{
            return garageRepository.save(garage);
        } catch (Exception e){
            throw new ServiceException("Fehler beim Speichern der Garage", e);
        }
    }
}
