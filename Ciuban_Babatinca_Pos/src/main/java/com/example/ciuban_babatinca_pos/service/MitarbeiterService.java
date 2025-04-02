package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterCreateCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateTelCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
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

    @Transactional
    public Mitarbeiter createMitarbeiter(MitarbeiterCreateCommand command) {
        Mitarbeiter mitarbeiter = new Mitarbeiter();
        mitarbeiter.setVorname(command.vorname());
        mitarbeiter.setNachname(command.nachname());
        mitarbeiter.setTelefonnummer(command.tel());
        mitarbeiter.setEmail(command.email());
        mitarbeiter.setMitarbeiterTyp(command.typ());

        try {
            return mitarbeiterRepository.save(mitarbeiter);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern des Mitarbeiters", e);
        }
    }

    public List<Mitarbeiter> getAll() {
        return mitarbeiterRepository.findAll();
    }

    public Optional<Mitarbeiter> getMitarbeiter(Long mitarbeiterId) {
        return mitarbeiterRepository.findById(new Person.PersonId(mitarbeiterId));
    }

    @Transactional
    public Mitarbeiter updateMitarbeiterEmail(MitarbeiterUpdateEmailCommand command) {
        Optional<Mitarbeiter> optionalMitarbeiter = getMitarbeiter(command.mitarbeiterId());
        if (optionalMitarbeiter.isPresent()) {
            Mitarbeiter mitarbeiter = optionalMitarbeiter.get();
            mitarbeiter.setEmail(command.email());
            return mitarbeiterRepository.save(mitarbeiter);
        } else {
            throw new ServiceException("Mitarbeiter nicht gefunden");
        }
    }

    @Transactional
    public Mitarbeiter updateMitarbeiterTel(MitarbeiterUpdateTelCommand command) {
        Optional<Mitarbeiter> optionalMitarbeiter = getMitarbeiter(command.mitarbeiterId());
        if (optionalMitarbeiter.isPresent()) {
            Mitarbeiter mitarbeiter = optionalMitarbeiter.get();
            mitarbeiter.setTelefonnummer(command.tel());
            return mitarbeiterRepository.save(mitarbeiter);
        } else {
            throw new ServiceException("Mitarbeiter nicht gefunden");
        }
    }

    @Transactional
    public void deleteMitarbeiter(long id) {
        Optional<Mitarbeiter> mitarbeiter = mitarbeiterRepository.findById(new Person.PersonId(id));
        if (mitarbeiter.isPresent()) {
            mitarbeiterRepository.delete(mitarbeiter.get());
        } else {
            throw new ServiceException("Mitarbeiter nicht gefunden");
        }
    }
}
