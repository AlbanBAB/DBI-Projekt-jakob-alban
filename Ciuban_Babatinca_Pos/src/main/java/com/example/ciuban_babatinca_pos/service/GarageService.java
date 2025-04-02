package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageCreateCommand;
import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageUpdateAufsichtCommand;
import com.example.ciuban_babatinca_pos.domain.Garage;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.persistence.GarageRepository;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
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
    private final ApiKeyService apiKeyService;


    @Transactional
    public Garage createGarage(String apiKey, GarageCreateCommand command) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }

        Garage garage = new Garage();
        garage.setBezeichnung(command.bezeichnung());
        garage.setPlaetze(command.plaetze());
        garage.setAdresse(command.adresse());

        Mitarbeiter aufsicht = mitarbeiterRepository.findById(new Person.PersonId(command.mitarbeiterId()))
                .orElseThrow(() -> new EntityNotFoundException("Mitarbeiter nicht gefunden"));
        garage.setAufsicht(aufsicht);

        try {
            return garageRepository.save(garage);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern der Garage", e);
        }
    }

    public List<Garage> getAll() {
        return garageRepository.findAll();
    }

    public Optional<Garage> getGarage(Long garageId) {
        return garageRepository.findById(new Garage.GarageID(garageId));
    }

    @Transactional
    public Garage updateGaragemitarbeiter(String apiKey, GarageUpdateAufsichtCommand command) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }

        Garage garage = garageRepository.findById(new Garage.GarageID(command.garageId()))
                .orElseThrow(() -> new ServiceException("Garage nicht gefunden"));

        Mitarbeiter mitarbeiter = mitarbeiterRepository.findById(new Person.PersonId(command.mitarbeiterId()))
                .orElseThrow(() -> new EntityNotFoundException("Mitarbeiter nicht gefunden"));

        garage.setAufsicht(mitarbeiter);
        return garageRepository.save(garage);
    }

    @Transactional
    public void deleteGarage(String apiKey, Long id) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }

        Garage garage = garageRepository.findById(new Garage.GarageID(id))
                .orElseThrow(() -> new ServiceException("Garage nicht gefunden"));
        garageRepository.delete(garage);
    }
}
