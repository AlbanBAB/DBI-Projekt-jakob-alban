package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.*;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.persistence.KaeuferRepository;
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

    @Transactional
    public Kaeufer createKaeufer(KaeuferCreateCommand command) {
        Kaeufer kaeufer = new Kaeufer(
                command.vorname(),
                command.nachname(),
                command.tel(),
                command.email(),
                command.adresse()
        );

        try {
            return kaeuferRepository.save(kaeufer);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern des Kaeufers", e);
        }
    }

    public List<Kaeufer> getAll() {
        return kaeuferRepository.findAll();
    }

    public Optional<Kaeufer> getKaeufer(Long kaeuferId) {
        return kaeuferRepository.findById(new Kaeufer.PersonId(kaeuferId));
    }

    @Transactional
    public Kaeufer updateKaeuferEmail(KaeuferUpdateEmailCommand command) {
        return kaeuferRepository.findById(new Kaeufer.PersonId(command.kaeuferId()))
                .map(kaeufer -> {
                    kaeufer.setEmail(command.email());
                    return kaeuferRepository.save(kaeufer);
                }).orElseThrow(() -> new ServiceException("Kaeufer konnte nicht gefunden werden"));
    }

    @Transactional
    public Kaeufer updateKaeuferTel(KaeuferUpdateTelCommand command) {
        return kaeuferRepository.findById(new Kaeufer.PersonId(command.kaeuferId()))
                .map(kaeufer -> {
                    kaeufer.setTelefonnummer(command.tel());
                    return kaeuferRepository.save(kaeufer);
                }).orElseThrow(() -> new ServiceException("Kaeufer konnte nicht gefunden werden"));
    }

    @Transactional
    public Kaeufer updateKaeuferAdresse(KaeuferUpdateAdresseCommand command) {
        return kaeuferRepository.findById(new Kaeufer.PersonId(command.kaeuferId()))
                .map(kaeufer -> {
                    kaeufer.setAdresse(command.adresse());
                    return kaeuferRepository.save(kaeufer);
                }).orElseThrow(() -> new ServiceException("Kaeufer konnte nicht gefunden werden"));
    }

    @Transactional
    public void deleteKaeufer(Long kaeuferId) {
        Optional<Kaeufer> kaeufer = kaeuferRepository.findById(new Kaeufer.PersonId(kaeuferId));
        if (kaeufer.isPresent()) {
            kaeuferRepository.delete(kaeufer.get());
        } else {
            throw new ServiceException("Kaeufer nicht gefunden");
        }
    }
}
