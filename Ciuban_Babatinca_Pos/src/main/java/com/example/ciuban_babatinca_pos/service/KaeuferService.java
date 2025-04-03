package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.*;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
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
public class KaeuferService {
    private final KaeuferRepository kaeuferRepository;
    private final ApiKeyService apiKeyService;

    @Transactional
    public Kaeufer createKaeufer(String apiKey, KaeuferCreateCommand command) {
        validateApiKey(apiKey);

        try {
            Kaeufer kaeufer = new Kaeufer(
                    command.vorname(),
                    command.nachname(),
                    new Telefonnummer(command.tel()),
                    new Email(command.email()),
                    command.adresse()
            );
            return kaeuferRepository.save(kaeufer);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern des Käufers", e);
        }
    }

    public List<Kaeufer> getAll() {
        return kaeuferRepository.findAll();
    }

    public Optional<Kaeufer> getKaeufer(Long kaeuferId) {
        return Optional.ofNullable(kaeuferRepository.findById(new Kaeufer.PersonId(kaeuferId))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + kaeuferId + " nicht gefunden")));
    }

    @Transactional
    public Kaeufer updateKaeuferEmail(String apiKey, KaeuferUpdateEmailCommand command) {
        validateApiKey(apiKey);

        Kaeufer kaeufer = kaeuferRepository.findById(new Kaeufer.PersonId(command.kaeuferId()))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + command.kaeuferId() + " nicht gefunden"));

        kaeufer.setEmail(new Email(command.email()));
        return kaeuferRepository.save(kaeufer);
    }

    @Transactional
    public Kaeufer updateKaeuferTel(String apiKey, KaeuferUpdateTelCommand command) {
        validateApiKey(apiKey);

        Kaeufer kaeufer = kaeuferRepository.findById(new Kaeufer.PersonId(command.kaeuferId()))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + command.kaeuferId() + " nicht gefunden"));

        kaeufer.setTelefonnummer(new Telefonnummer(command.tel()));
        return kaeuferRepository.save(kaeufer);
    }

    @Transactional
    public Kaeufer updateKaeuferAdresse(String apiKey, KaeuferUpdateAdresseCommand command) {
        validateApiKey(apiKey);

        Kaeufer kaeufer = kaeuferRepository.findById(new Kaeufer.PersonId(command.kaeuferId()))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + command.kaeuferId() + " nicht gefunden"));

        kaeufer.setAdresse(command.adresse());
        return kaeuferRepository.save(kaeufer);
    }

    @Transactional
    public void deleteKaeufer(String apiKey, Long kaeuferId) {
        validateApiKey(apiKey);

        Kaeufer kaeufer = kaeuferRepository.findById(new Kaeufer.PersonId(kaeuferId))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + kaeuferId + " nicht gefunden"));

        try {
            kaeuferRepository.delete(kaeufer);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Löschen des Käufers", e);
        }
    }

    private void validateApiKey(String apiKey) {
        if (apiKeyService.validateApiKey(apiKey).isEmpty()) {
            throw new SecurityException("Ungültiger API-Key!");
        }
    }
}
