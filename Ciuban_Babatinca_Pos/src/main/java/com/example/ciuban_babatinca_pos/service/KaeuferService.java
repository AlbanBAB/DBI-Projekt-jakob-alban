package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.*;
import com.example.ciuban_babatinca_pos.domain.*;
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
public class KaeuferService {
    private final KaeuferRepository kaeuferRepository;
    private final ApiKeyService apiKeyService;
    private final MeterRegistry meterRegistry;

    @Transactional
    public Kaeufer createKaeufer(String apiKey, KaeuferCreateCommand command) {
        validateApiKey(apiKey);

        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            Kaeufer kaeufer = new Kaeufer(
                    command.vorname(),
                    command.nachname(),
                    new Telefonnummer(command.tel()),
                    new Email(command.email()),
                    command.adresse()
            );
            Kaeufer savedKaeufer = kaeuferRepository.save(kaeufer);
            meterRegistry.counter("kaeufer.created.count").increment();
            sample.stop(meterRegistry.timer("kaeufer.create.timer"));
            return savedKaeufer;
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern des Käufers", e);
        }
    }

    public List<Kaeufer> getAll() {

        Timer.Sample sample = Timer.start(meterRegistry);
        List<Kaeufer> kaeufers = kaeuferRepository.findAll();
        sample.stop(meterRegistry.timer("kaeufer.getAll.timer"));
        return kaeufers;
    }

    public Optional<Kaeufer> getKaeufer(Long kaeuferId) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try{
         Optional<Kaeufer> kaeufer=Optional.ofNullable(kaeuferRepository.findById(new Person.PersonId(kaeuferId))
                .orElseThrow(() -> new EntityNotFoundException("Kaeufer mit ID " + kaeuferId + " nicht gefunden")));
            sample.stop(meterRegistry.timer("kaeufer.getById.timer"));
            return kaeufer;
    }catch(Exception e){
            meterRegistry.counter("kaeufer.get.error.count").increment();
            throw e;
        }}

    @Transactional
    public Kaeufer updateKaeuferEmail(String apiKey, KaeuferUpdateEmailCommand command) {
        validateApiKey(apiKey);
     Timer.Sample sample = Timer.start(meterRegistry);
     try {
         Kaeufer kaeufer = kaeuferRepository.findById(new Kaeufer.PersonId(command.kaeuferId()))
                 .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + command.kaeuferId() + " nicht gefunden"));

         kaeufer.setEmail(new Email(command.email()));
         Kaeufer savedKaeufer = kaeuferRepository.save(kaeufer);
         meterRegistry.counter("kaeufer.updated.email.count").increment();
         return savedKaeufer;
     }catch(Exception e){
         meterRegistry.counter("kaeufer.updated.email.error.count").increment();
         throw e;
     }
    }

    @Transactional
    public Kaeufer updateKaeuferTel(String apiKey, KaeuferUpdateTelCommand command) {
        validateApiKey(apiKey);
        Timer.Sample sample = Timer.start(meterRegistry);

        try{
        Kaeufer kaeufer = kaeuferRepository.findById(new Kaeufer.PersonId(command.kaeuferId()))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + command.kaeuferId() + " nicht gefunden"));

        kaeufer.setTelefonnummer(new Telefonnummer(command.tel()));
        Kaeufer savedKaeufer = kaeuferRepository.save(kaeufer);
        meterRegistry.counter("kaeufer.updated.tel.count").increment();
        return savedKaeufer;
    }catch(Exception e){
            meterRegistry.counter("kaeufer.updated.tel.error.count").increment();
            throw e;
        }}

    @Transactional
    public Kaeufer updateKaeuferAdresse(String apiKey, KaeuferUpdateAdresseCommand command) {
        validateApiKey(apiKey);

        Timer.Sample sample = Timer.start(meterRegistry);
        try{
        Kaeufer kaeufer = kaeuferRepository.findById(new Kaeufer.PersonId(command.kaeuferId()))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + command.kaeuferId() + " nicht gefunden"));

        kaeufer.setAdresse(command.adresse());
        Kaeufer savedKaeufer = kaeuferRepository.save(kaeufer);
        meterRegistry.counter("kaeufer.updated.adresse.count").increment();
        return savedKaeufer;
    }catch(Exception e){
            meterRegistry.counter("kaeufer.updated.adresse.error.count").increment();
            throw e;
        }}

    @Transactional
    public void deleteKaeufer(String apiKey, Long kaeuferId) {
        validateApiKey(apiKey);

        Timer.Sample sample = Timer.start(meterRegistry);

        try{
        Kaeufer kaeufer = kaeuferRepository.findById(new Kaeufer.PersonId(kaeuferId))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + kaeuferId + " nicht gefunden"));


            kaeuferRepository.delete(kaeufer);
            meterRegistry.counter("kaeufer.deleted.count").increment();
        } catch (Exception e) {
            meterRegistry.counter("kaeufer.delete.error.count").increment();
            throw e;
        }
    }

    private void validateApiKey(String apiKey) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }
    }
}
