package com.example.ciuban_babatinca_pos.service;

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

    public Kaeufer createKaeufer(String vorname, String nachname, Telefonnummer tel, Email email, Adresse adresse){
        Kaeufer kaeufer = new Kaeufer();
        kaeufer.setVorname(vorname);
        kaeufer.setNachname(nachname);
        kaeufer.setTelefonnummer(tel);
        kaeufer.setEmail(email);
        kaeufer.setAdresse(adresse);

        try{
            return kaeuferRepository.save(kaeufer);
        } catch(Exception e){
            throw new ServiceException("Fehler beim Speichern des Kaeufers", e);
        }
    }


    public List<Kaeufer> getAll() {
        return kaeuferRepository.findAll();
    }

    public Optional<Kaeufer> getKaeufer(Long kaeuferId) {
        return kaeuferRepository.findById(new Kaeufer.PersonId(kaeuferId));
    }
}
