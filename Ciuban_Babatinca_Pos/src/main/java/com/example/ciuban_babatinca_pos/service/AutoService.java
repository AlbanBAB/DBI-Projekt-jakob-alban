package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoCreateCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateFarbeCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateVorbesitzerCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.foundation.JavaTimeFactory;
import com.example.ciuban_babatinca_pos.persistence.AutoRepository;
import com.example.ciuban_babatinca_pos.persistence.KaeuferRepository;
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
public class AutoService {
    private final AutoRepository autoRepository;
    private final KaeuferRepository kaeuferRepository;
    private final JavaTimeFactory javaTimeFactory;
    private final ApiKeyService apiKeyService;

    @Transactional
    public Auto createAuto(String apiKey, AutoCreateCommand command) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }

        Auto auto = new Auto();
        auto.setKennzeichen(new Kennzeichen(command.kennzeichen()));
        auto.setGarantie(javaTimeFactory.getFutureDate(2));
        auto.setFarbe(command.farbe());
        auto.setVorbesitzer(command.vorbesitzer());
        auto.setModell(command.modell());

        Kaeufer kaeufer = kaeuferRepository.findById(new Person.PersonId(command.kaeuferId()))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + command.kaeuferId() + " nicht gefunden"));
        auto.setBesitzer(kaeufer);

        try {
            return autoRepository.save(auto);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern des Autos", e);
        }
    }





    public List<Auto> getAll() {
        return autoRepository.findAll();
    }

    public Optional<Auto> getAuto(Long autoId) {
        return autoRepository.findById(new Auto.AutoId(autoId));
    }

    @Transactional(readOnly = false)
    public Auto updateAutoFarbe(String apiKey, AutoUpdateFarbeCommand command) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }

        Optional<Auto> optionalAuto = autoRepository.findById(new Auto.AutoId(command.autoId()));
        if (optionalAuto.isPresent()) {
            Auto auto = optionalAuto.get();
            auto.setFarbe(command.farbe());
            return autoRepository.save(auto);
        } else {
            throw new ServiceException("Auto nicht gefunden");
        }
    }

    @Transactional(readOnly = false)
    public Auto updateAutoVorbesitzer(String apiKey, AutoUpdateVorbesitzerCommand command) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }

        Optional<Auto> optionalAuto = autoRepository.findById(new Auto.AutoId(command.autoId()));

        if (optionalAuto.isPresent()) {
            Auto auto = optionalAuto.get();
            auto.setVorbesitzer(command.vorbesitzer());
            return autoRepository.save(auto);
        } else {
            throw new ServiceException("Auto nicht gefunden");
        }
    }


    @Transactional
    public void deleteAuto(String apiKey, Long id) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }

        Optional<Auto> optionalAuto = autoRepository.findById(new Auto.AutoId(id));
        if (optionalAuto.isPresent()) {
            autoRepository.delete(optionalAuto.get());
        } else {
            throw new RuntimeException("Auto mit ID " + id + " nicht gefunden");
        }
    }


}
