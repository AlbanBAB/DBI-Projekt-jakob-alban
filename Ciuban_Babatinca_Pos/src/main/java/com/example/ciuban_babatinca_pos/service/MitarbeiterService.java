package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterCreateCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateTelCommand;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.Person;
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
public class MitarbeiterService {
    private final MitarbeiterRepository mitarbeiterRepository;
    private final ApiKeyService apiKeyService;

    @Transactional
    public Mitarbeiter createMitarbeiter(String apiKey, MitarbeiterCreateCommand command) {
        validateApiKey(apiKey);

        try {
            Mitarbeiter mitarbeiter = new Mitarbeiter();
            mitarbeiter.setVorname(command.vorname());
            mitarbeiter.setNachname(command.nachname());
            mitarbeiter.setTelefonnummer(command.tel());
            mitarbeiter.setEmail(command.email());
            mitarbeiter.setMitarbeiterTyp(command.typ());

            return mitarbeiterRepository.save(mitarbeiter);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern des Mitarbeiters", e);
        }
    }

    public List<Mitarbeiter> getAll() {
        return mitarbeiterRepository.findAll();
    }

    public Optional<Mitarbeiter> getMitarbeiter(Long mitarbeiterId) {
        return Optional.ofNullable(mitarbeiterRepository.findById(new Person.PersonId(mitarbeiterId))
                .orElseThrow(() -> new EntityNotFoundException("Mitarbeiter mit ID " + mitarbeiterId + " nicht gefunden")));
    }

    @Transactional
    public Mitarbeiter updateMitarbeiterEmail(String apiKey, MitarbeiterUpdateEmailCommand command) {
        validateApiKey(apiKey);

        Mitarbeiter mitarbeiter = mitarbeiterRepository.findById(new Kaeufer.PersonId(command.mitarbeiterId()))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + command.mitarbeiterId() + " nicht gefunden"));

        mitarbeiter.setEmail(command.email());
        return mitarbeiterRepository.save(mitarbeiter);
    }

    @Transactional
    public Mitarbeiter updateMitarbeiterTel(String apiKey, MitarbeiterUpdateTelCommand command) {
        validateApiKey(apiKey);

        Mitarbeiter mitarbeiter = mitarbeiterRepository.findById(new Kaeufer.PersonId(command.mitarbeiterId()))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + command.mitarbeiterId() + " nicht gefunden"));
        mitarbeiter.setTelefonnummer(command.tel());
        return mitarbeiterRepository.save(mitarbeiter);
    }

    @Transactional
    public void deleteMitarbeiter(String apiKey, long id) {
        validateApiKey(apiKey);

        Mitarbeiter mitarbeiter = mitarbeiterRepository.findById(new Kaeufer.PersonId(id))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + id + " nicht gefunden"));
        try {
            mitarbeiterRepository.delete(mitarbeiter);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Löschen des Mitarbeiters", e);
        }
    }

    private void validateApiKey(String apiKey) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }
    }
}
