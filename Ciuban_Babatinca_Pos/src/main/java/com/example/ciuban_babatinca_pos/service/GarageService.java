package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageCreateCommand;
import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageUpdateAufsichtCommand;
import com.example.ciuban_babatinca_pos.domain.Garage;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.persistence.GarageRepository;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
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
    private final MeterRegistry meterRegistry;

    @Transactional
    public Garage createGarage(String apiKey, GarageCreateCommand command) {
        validateApiKey(apiKey);

        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            Garage garage = new Garage();
            garage.setBezeichnung(command.bezeichnung());
            garage.setPlaetze(command.plaetze());
            garage.setAdresse(command.adresse());

            Mitarbeiter aufsicht = mitarbeiterRepository.findById(new Person.PersonId(command.mitarbeiterId()))
                    .orElseThrow(() -> new EntityNotFoundException("Mitarbeiter mit ID " + command.mitarbeiterId() + " nicht gefunden"));
            garage.setAufsicht(aufsicht);

            Garage savedGarage = garageRepository.save(garage);
            meterRegistry.counter("garage.created.count").increment();
            sample.stop(meterRegistry.timer("garage.create.timer"));
            return savedGarage;
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern der Garage", e);
        }
    }

    public List<Garage> getAll() {

        Timer.Sample sample = Timer.start(meterRegistry);
        List<Garage> garages = garageRepository.findAll();
        sample.stop(meterRegistry.timer("garage.getAll.timer"));
        return garages;
    }

    public Optional<Garage> getGarage(Long garageId) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            Optional<Garage> garage = Optional.ofNullable(garageRepository.findById(new Garage.GarageID(garageId))
                    .orElseThrow(() -> new EntityNotFoundException("Garage mit ID " + garageId + " nicht gefunden")));
            return garage;
        }
        catch(Exception e){
            meterRegistry.counter("garage.get.timer.error").increment();
            throw e;
        }
    }

    @Transactional
    public Garage updateGaragemitarbeiter(String apiKey, GarageUpdateAufsichtCommand command) {
        validateApiKey(apiKey);
Timer.Sample sample = Timer.start(meterRegistry);
try {
    Garage garage = garageRepository.findById(new Garage.GarageID(command.garageId()))
            .orElseThrow(() -> new EntityNotFoundException("Garage mit ID " + command.garageId() + " nicht gefunden"));

    Mitarbeiter mitarbeiter = mitarbeiterRepository.findById(new Person.PersonId(command.mitarbeiterId()))
            .orElseThrow(() -> new EntityNotFoundException("Mitarbeiter mit ID " + command.mitarbeiterId() + " nicht gefunden"));

    garage.setAufsicht(mitarbeiter);
    Garage savedGarage = garageRepository.save(garage);
    meterRegistry.counter("garage.updateAufsicht.count").increment();
    return savedGarage;

}catch(Exception e){
    meterRegistry.counter("garage.updateAufsicht.error").increment();
    throw e;
}
    }

    @Transactional
    public void deleteGarage(String apiKey, Long id) {
        validateApiKey(apiKey);

        Timer.Sample sample = Timer.start(meterRegistry);
        try{
        Garage garage = garageRepository.findById(new Garage.GarageID(id))
                .orElseThrow(() -> new EntityNotFoundException("Garage mit ID " + id + " nicht gefunden"));


            garageRepository.delete(garage);
            meterRegistry.counter("garage.deleted.count").increment();
        } catch (Exception e) {
            meterRegistry.counter("garage.delete.error").increment();
            throw e;
        }
    }

    private void validateApiKey(String apiKey) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }
    }
}
