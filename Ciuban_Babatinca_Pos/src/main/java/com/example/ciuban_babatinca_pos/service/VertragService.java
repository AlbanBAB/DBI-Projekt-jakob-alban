package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.VertragCommands.*;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.persistence.AutoRepository;
import com.example.ciuban_babatinca_pos.persistence.KaeuferRepository;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
import com.example.ciuban_babatinca_pos.persistence.VertragRepository;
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
public class VertragService {
    private final VertragRepository vertragRepository;
    private final MitarbeiterRepository mitarbeiterRepository;
    private final KaeuferRepository kaeuferRepository;
    private final AutoRepository autoRepository;
    private final ApiKeyService apiKeyService;
    private final MeterRegistry meterRegistry;

    @Transactional
    public Vertrag createVertrag(String apiKey, VertragCreateCommand command) {
        validateApiKey(apiKey);
        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            Auto auto = autoRepository.findById(new Auto.AutoId(command.autoId()))
                    .orElseThrow(() -> new EntityNotFoundException("Auto not found"));

            Kaeufer kaeufer = kaeuferRepository.findById(new Person.PersonId(command.kaeuferId()))
                    .orElseThrow(() -> new EntityNotFoundException("Kaeufer not found"));

            Mitarbeiter mitarbeiter = mitarbeiterRepository.findById(new Person.PersonId(command.mitarbeiterId()))
                    .orElseThrow(() -> new EntityNotFoundException("Mitarbeiter not found"));

            Vertrag vertrag = new Vertrag();
            vertrag.setAuto(auto);
            vertrag.setKaeufer(kaeufer);
            vertrag.setVerkaeufer(mitarbeiter);

            Vertrag savedVertrag = vertragRepository.save(vertrag);
            meterRegistry.counter("vertrag.created.count").increment();
            sample.stop(meterRegistry.timer("vertrag.create.timer"));
            return savedVertrag;
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern des Vertrages", e);
        }
    }

    public List<Vertrag> getAll() {
        Timer.Sample sample = Timer.start(meterRegistry);
        List<Vertrag> vertrags = vertragRepository.findAll();
        sample.stop(meterRegistry.timer("vertrag.getAll.timer"));
        return vertrags;
    }

    public Optional<Vertrag> getVertrag(Long vertragId) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try{
        Optional<Vertrag> vertrag=Optional.ofNullable(vertragRepository.findById(new Vertrag.VertragId(vertragId))
                .orElseThrow(() -> new EntityNotFoundException("Vertrag mit ID " + vertragId + " nicht gefunden")));
        sample.stop(meterRegistry.timer("vertrag.getById.timer"));
        return vertrag;}
        catch(Exception e){
            meterRegistry.counter("vertrag.getById.error.count").increment();
            throw e;
        }
    }

    @Transactional
    public Vertrag updateVertragAuto(String apiKey, VertragUpdateAutoCommand command) {
        validateApiKey(apiKey);
        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            Vertrag vertrag = vertragRepository.findById(new Vertrag.VertragId(command.vertragId()))
                    .orElseThrow(() -> new EntityNotFoundException("Vertrag mit ID " + command.vertragId() + " nicht gefunden"));

            Auto auto = autoRepository.findById(new Auto.AutoId(command.autoId()))
                    .orElseThrow(() -> new EntityNotFoundException("Auto mit ID " + command.autoId() + " nicht gefunden"));

            vertrag.setAuto(auto);
            Vertrag savedVertrag = vertragRepository.save(vertrag);
            meterRegistry.counter("vertrag.updateAuto.count").increment();
            return savedVertrag;
        }catch(Exception e){
            meterRegistry.counter("vertrag.updateAuto.error.count").increment();
            throw e;
        }
    }


    @Transactional
    public Vertrag updateVertragKaeufer(String apiKey, VertragUpdateKaeuferCommand command) {
        validateApiKey(apiKey);
        Timer.Sample sample = Timer.start(meterRegistry);

        try{
        Vertrag vertrag = vertragRepository.findById(new Vertrag.VertragId(command.vertragId()))
                .orElseThrow(() -> new EntityNotFoundException("Vertrag mit ID " + command.vertragId() + " nicht gefunden"));

        Kaeufer kaeufer = kaeuferRepository.findById(new Person.PersonId(command.KaeuferId()))
                .orElseThrow(() -> new EntityNotFoundException("Kaeufer mit ID " + command.KaeuferId() + " nicht gefunden"));

        vertrag.setKaeufer(kaeufer);
        Vertrag savedVertrag = vertragRepository.save(vertrag);
        meterRegistry.counter("vertrag.updateKaeufer.count").increment();
        return savedVertrag;
    }catch(Exception e){
          meterRegistry.counter("vertrag.updateKaeufer.error.count").increment();
          throw e;
    }}

    @Transactional
    public void deleteVertrag(String apiKey, Long vertragId) {
        validateApiKey(apiKey);
        Timer.Sample sample = Timer.start(meterRegistry);

        try{
        Vertrag vertrag = vertragRepository.findById(new Vertrag.VertragId(vertragId))
                .orElseThrow(() -> new EntityNotFoundException("Vertrag mit ID " + vertragId + " nicht gefunden"));


            vertragRepository.delete(vertrag);
            meterRegistry.counter("vertrag.deleted.count").increment();
        } catch (Exception e) {
            meterRegistry.counter("vertrag.delete.error.count").increment();
          throw e;
        }
    }

    private void validateApiKey(String apiKey) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }
    }
}
