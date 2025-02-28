package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.MitarbeiterTyp;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}
