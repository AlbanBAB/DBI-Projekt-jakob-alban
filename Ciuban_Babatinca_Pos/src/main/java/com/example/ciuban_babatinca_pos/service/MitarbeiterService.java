package com.example.ciuban_babatinca_pos.service;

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

    public Mitarbeiter createMitarbeiter(String vorname, String nachname, Telefonnummer tel, Email email, MitarbeiterTyp typ){
        Mitarbeiter mitarbeiter = new Mitarbeiter();
        mitarbeiter.setVorname(vorname);
        mitarbeiter.setNachname(nachname);
        mitarbeiter.setTelefonnummer(tel);
        mitarbeiter.setEmail(email);
        mitarbeiter.setMitarbeiterTyp(typ);

        try{
            return mitarbeiterRepository.save(mitarbeiter);
        } catch(Exception e){
            throw new ServiceException("Fehler beim Speichern des Mitarbeiters", e);
        }
    }

    public List<Mitarbeiter> getAll() {
        return mitarbeiterRepository.findAll();
    }

    public Optional<Mitarbeiter> getMitarbeiter(Long mitarbeiterId) {
        return mitarbeiterRepository.findById(new Person.PersonId(mitarbeiterId));
    }
}
