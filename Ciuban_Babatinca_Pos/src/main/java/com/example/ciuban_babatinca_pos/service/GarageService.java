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
        validateApiKey(apiKey);

        try {
            Garage garage = new Garage();
            garage.setBezeichnung(command.bezeichnung());
            garage.setPlaetze(command.plaetze());
            garage.setAdresse(command.adresse());

            Mitarbeiter aufsicht = mitarbeiterRepository.findById(new Person.PersonId(command.mitarbeiterId()))
                    .orElseThrow(() -> new EntityNotFoundException("Mitarbeiter mit ID " + command.mitarbeiterId() + " nicht gefunden"));
            garage.setAufsicht(aufsicht);

            return garageRepository.save(garage);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern der Garage", e);
        }
    }

    public List<Garage> getAll() {
        return garageRepository.findAll();
    }

    public Optional<Garage> getGarage(Long garageId) {
        return Optional.ofNullable(garageRepository.findById(new Garage.GarageID(garageId))
                .orElseThrow(() -> new EntityNotFoundException("Garage mit ID " + garageId + " nicht gefunden")));
    }

    @Transactional
    public Garage updateGaragemitarbeiter(String apiKey, GarageUpdateAufsichtCommand command) {
        validateApiKey(apiKey);

        Garage garage = garageRepository.findById(new Garage.GarageID(command.garageId()))
                .orElseThrow(() -> new EntityNotFoundException("Garage mit ID " + command.garageId() + " nicht gefunden"));

        Mitarbeiter mitarbeiter = mitarbeiterRepository.findById(new Person.PersonId(command.mitarbeiterId()))
                .orElseThrow(() -> new EntityNotFoundException("Mitarbeiter mit ID " + command.mitarbeiterId() + " nicht gefunden"));

        garage.setAufsicht(mitarbeiter);
        return garageRepository.save(garage);
    }

    @Transactional
    public void deleteGarage(String apiKey, Long id) {
        validateApiKey(apiKey);

        Garage garage = garageRepository.findById(new Garage.GarageID(id))
                .orElseThrow(() -> new EntityNotFoundException("Garage mit ID " + id + " nicht gefunden"));

        try {
            garageRepository.delete(garage);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Löschen der Garage", e);
        }
    }

    private void validateApiKey(String apiKey) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }
    }
}
