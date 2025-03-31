package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.domain.Garage;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.persistence.GarageRepository;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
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
public class GarageService {
    private final GarageRepository garageRepository;
    private final MitarbeiterRepository mitarbeiterRepository;

    @Transactional
    public Garage createGarage(String bezeichnung, int plaetze, Adresse adresse, Long mitarbeiterId) {
        Garage garage = new Garage();
        garage.setBezeichnung(bezeichnung);
        garage.setPlaetze(plaetze);
        garage.setAdresse(adresse);


        Mitarbeiter aufsicht = mitarbeiterRepository.findById(new Person.PersonId(mitarbeiterId))
                .orElseThrow(() -> new EntityNotFoundException("Mitarbeiter not found"));
        garage.setAufsicht(aufsicht);
        try{
            return garageRepository.save(garage);
        } catch (Exception e){
            throw new ServiceException("Fehler beim Speichern der Garage", e);
        }

    }

    public List<Garage> getAll() {
        return garageRepository.findAll();
    }

    public Optional<Garage> getGarage(Long garageId) {
        return garageRepository.findById(new Garage.GarageID(garageId));
    }


    @Transactional(readOnly=false)
    public Garage updateGaragemitarbeiter(Long id, Mitarbeiter mitarbeiter) {
        Optional<Garage> optionalgarage = garageRepository.findById(new Garage.GarageID(id));
       if(optionalgarage.isPresent()){
           Garage garage = optionalgarage.get();
           garage.setAufsicht(mitarbeiter);
           return garageRepository.save(garage);
       }else{
           throw new ServiceException("Fehler beim Speichern");
       }
    }


@Transactional
    public void deleteGarage(Long id) {
        Optional<Garage> garage = garageRepository.findById(new Garage.GarageID(id));
        if(garage.isPresent()){
            garageRepository.delete(garage.get());
        }else
        {
            throw new ServiceException("Fehler beim Speichern");
        }
}

}
