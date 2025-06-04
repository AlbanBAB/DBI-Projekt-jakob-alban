package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoCreateCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateFarbeCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateVorbesitzerCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.foundation.JavaTimeFactory;
import com.example.ciuban_babatinca_pos.persistence.AutoRepository;
import com.example.ciuban_babatinca_pos.persistence.KaeuferRepository;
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
public class AutoService {
    private final AutoRepository autoRepository;
    private final KaeuferRepository kaeuferRepository;
    private final JavaTimeFactory javaTimeFactory;
    private final ApiKeyService apiKeyService;
    private final MeterRegistry meterRegistry;

    @Transactional
    public Auto createAuto(String apiKey, AutoCreateCommand command) {
        validateApiKey(apiKey);

        Timer.Sample sample = Timer.start(meterRegistry);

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

            Auto savedAuto = autoRepository.save(auto);
            meterRegistry.counter("auto.created.count").increment();
            sample.stop(meterRegistry.timer("auto.create.timer"));
            return savedAuto;
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern des Autos", e);
        }
    }

    public List<Auto> getAll() {

        Timer.Sample sample = Timer.start(meterRegistry);
        List<Auto> autos = autoRepository.findAll();
        sample.stop(meterRegistry.timer("auto.getAll.timer"));
        return autos;
    }

    public Optional<Auto> getAuto(Long autoId) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
          Optional<Auto> auto  = Optional.ofNullable(autoRepository.findById(new Auto.AutoId(autoId))
                    .orElseThrow(() -> new EntityNotFoundException("Auto mit ID " + autoId + " nicht gefunden")));
              sample.stop(meterRegistry.timer("auto.get.timer"));
              return auto;
        }catch(Exception e){
            meterRegistry.counter("auto.get.error.count").increment();
            throw e;
        }

    }

    @Transactional
    public Auto updateAutoFarbe(String apiKey, AutoUpdateFarbeCommand command) {
        validateApiKey(apiKey);
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            Auto auto = autoRepository.findById(new Auto.AutoId(command.autoId()))
                    .orElseThrow(() -> new EntityNotFoundException("Auto mit ID " + command.autoId() + " nicht gefunden"));

            auto.setFarbe(command.farbe());
            Auto savedAuto = autoRepository.save(auto);
            meterRegistry.counter("auto.updateFarbe.count").increment();
            return savedAuto;
        }catch(Exception e){
            meterRegistry.counter("auto.updated.error.count").increment();
            throw e;
        }
    }

    @Transactional
    public Auto updateAutoVorbesitzer(String apiKey, AutoUpdateVorbesitzerCommand command) {
        validateApiKey(apiKey);
        Timer.Sample sample = Timer.start(meterRegistry);

        try{
        Auto auto = autoRepository.findById(new Auto.AutoId(command.autoId()))
                .orElseThrow(() -> new EntityNotFoundException("Auto mit ID " + command.autoId() + " nicht gefunden"));

        auto.setVorbesitzer(command.vorbesitzer());
        Auto savedAuto = autoRepository.save(auto);
        meterRegistry.counter("auto.updateVorbesitzer.count").increment();
        return savedAuto;
    }catch(Exception e){
            meterRegistry.counter("auto.updateVorbesitzer.error.count").increment();
            throw e;
        }
    }

    @Transactional
    public void deleteAuto(String apiKey, Long id) {
        validateApiKey(apiKey);

        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            Auto auto = autoRepository.findById(new Auto.AutoId(id))
                    .orElseThrow(() -> new EntityNotFoundException("Auto mit ID " + id + " nicht gefunden"));

            autoRepository.delete(auto);
            meterRegistry.counter("auto.deleted.count").increment();
        }catch(EntityNotFoundException e){
            meterRegistry.counter("auto.delete.error.count").increment();
            throw e;
        }
    }

    private void validateApiKey(String apiKey) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }
    }
}
