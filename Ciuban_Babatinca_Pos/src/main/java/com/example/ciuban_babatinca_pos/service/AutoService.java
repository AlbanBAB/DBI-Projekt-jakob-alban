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
        validateApiKey(apiKey);

        try {
            Auto auto = new Auto();
            auto.setKennzeichen(new Kennzeichen(command.kennzeichen()));
            auto.setGarantie(javaTimeFactory.getFutureDate(2));
            auto.setFarbe(command.farbe());
            auto.setVorbesitzer(command.vorbesitzer());
            auto.setModell(command.modell());

            if (command.kaeuferId() != null) {
                Kaeufer kaeufer = kaeuferRepository.findById(new Person.PersonId(command.kaeuferId()))
                        .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + command.kaeuferId() + " nicht gefunden"));
                auto.setBesitzer(kaeufer);
            } else {
                auto.setBesitzer(null);
            }

            return autoRepository.save(auto);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern des Autos", e);
        }
    }

    public List<Auto> getAll() {
        return autoRepository.findAll();
    }

    public Optional<Auto> getAuto(Long autoId) {
        return Optional.ofNullable(autoRepository.findById(new Auto.AutoId(autoId))
                .orElseThrow(() -> new EntityNotFoundException("Auto mit ID " + autoId + " nicht gefunden")));
    }

    @Transactional
    public Auto updateAutoFarbe(String apiKey, AutoUpdateFarbeCommand command) {
        validateApiKey(apiKey);

        Auto auto = autoRepository.findById(new Auto.AutoId(command.autoId()))
                .orElseThrow(() -> new EntityNotFoundException("Auto mit ID " + command.autoId() + " nicht gefunden"));

        auto.setFarbe(command.farbe());
        return autoRepository.save(auto);
    }

    @Transactional
    public Auto updateAutoVorbesitzer(String apiKey, AutoUpdateVorbesitzerCommand command) {
        validateApiKey(apiKey);

        Auto auto = autoRepository.findById(new Auto.AutoId(command.autoId()))
                .orElseThrow(() -> new EntityNotFoundException("Auto mit ID " + command.autoId() + " nicht gefunden"));

        auto.setVorbesitzer(command.vorbesitzer());
        return autoRepository.save(auto);
    }

    @Transactional
    public void deleteAuto(String apiKey, Long id) {
        validateApiKey(apiKey);

        Auto auto = autoRepository.findById(new Auto.AutoId(id))
                .orElseThrow(() -> new EntityNotFoundException("Auto mit ID " + id + " nicht gefunden"));

        autoRepository.delete(auto);
    }

    private void validateApiKey(String apiKey) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }
    }
}
