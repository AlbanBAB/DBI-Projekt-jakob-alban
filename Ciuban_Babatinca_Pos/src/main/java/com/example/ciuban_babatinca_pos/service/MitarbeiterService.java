package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterCreateCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateTelCommand;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.Person;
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
public class MitarbeiterService {
    private final MitarbeiterRepository mitarbeiterRepository;
    private final ApiKeyService apiKeyService;
    private final MeterRegistry meterRegistry;

    @Transactional
    public Mitarbeiter createMitarbeiter(String apiKey, MitarbeiterCreateCommand command) {
        validateApiKey(apiKey);

        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            Mitarbeiter mitarbeiter = new Mitarbeiter();
            mitarbeiter.setVorname(command.vorname());
            mitarbeiter.setNachname(command.nachname());
            mitarbeiter.setTelefonnummer(command.tel());
            mitarbeiter.setEmail(command.email());
            mitarbeiter.setMitarbeiterTyp(command.typ());

            Mitarbeiter savedMitarbeiter = mitarbeiterRepository.save(mitarbeiter);
            meterRegistry.counter("mitarbeiter.created.count").increment();
            sample.stop(meterRegistry.timer("mitarbeiter.create.timer"));
            return savedMitarbeiter;
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern des Mitarbeiters", e);
        }
    }

    public List<Mitarbeiter> getAll() {
        Timer.Sample sample = Timer.start(meterRegistry);
        List<Mitarbeiter> mitarbeiters = mitarbeiterRepository.findAll();
        sample.stop(meterRegistry.timer("mitarbeiter.getAll.timer"));
        return mitarbeiters;
    }

    public Optional<Mitarbeiter> getMitarbeiter(Long mitarbeiterId) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try{
        Optional<Mitarbeiter> mitarbeiter = Optional.ofNullable(mitarbeiterRepository.findById(new Person.PersonId(mitarbeiterId))
                .orElseThrow(() -> new EntityNotFoundException("Mitarbeiter mit ID " + mitarbeiterId + " nicht gefunden")));
        sample.stop(meterRegistry.timer("mitarbeiter.get.timer"));
        return mitarbeiter;
        } catch (Exception e) {
           meterRegistry.counter("mitarbeiter.get.error.count").increment();
            throw e;
        }
    }

    @Transactional
    public Mitarbeiter updateMitarbeiterEmail(String apiKey, MitarbeiterUpdateEmailCommand command) {
        validateApiKey(apiKey);
        Timer.Sample sample = Timer.start(meterRegistry);

        try{
        Mitarbeiter mitarbeiter = mitarbeiterRepository.findById(new Kaeufer.PersonId(command.mitarbeiterId()))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + command.mitarbeiterId() + " nicht gefunden"));

        mitarbeiter.setEmail(command.email());
        Mitarbeiter savedMitarbeiter = mitarbeiterRepository.save(mitarbeiter);
        meterRegistry.counter("mitarbeiter.updated.email.count").increment();
        return savedMitarbeiter;
    }
    catch(Exception e){
    meterRegistry.counter("mitarbeiter.updated.email.error.count").increment();
        throw e;
    }

    }

    @Transactional
    public Mitarbeiter updateMitarbeiterTel(String apiKey, MitarbeiterUpdateTelCommand command) {
        validateApiKey(apiKey);

        Timer.Sample sample = Timer.start(meterRegistry);
        try{
        Mitarbeiter mitarbeiter = mitarbeiterRepository.findById(new Kaeufer.PersonId(command.mitarbeiterId()))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + command.mitarbeiterId() + " nicht gefunden"));
        mitarbeiter.setTelefonnummer(command.tel());
        Mitarbeiter savedMitarbeiter = mitarbeiterRepository.save(mitarbeiter);
        meterRegistry.counter("mitarbeiter.updated.tel.count").increment();
        return savedMitarbeiter;
    }catch(Exception e){
        meterRegistry.counter("mitarbeiter.updated.tel.error.count").increment();
        throw e;}
    }

    @Transactional
    public void deleteMitarbeiter(String apiKey, long id) {
        validateApiKey(apiKey);

        Timer.Sample sample = Timer.start(meterRegistry);

        try{
        Mitarbeiter mitarbeiter = mitarbeiterRepository.findById(new Kaeufer.PersonId(id))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + id + " nicht gefunden"));

            mitarbeiterRepository.delete(mitarbeiter);
            meterRegistry.counter("mitarbeiter.deleted.count").increment();

        } catch (Exception e) {
            meterRegistry.counter("mitarbeiter.delete.error.count").increment();
            throw e;
        }
    }

    private void validateApiKey(String apiKey) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }
    }
}
