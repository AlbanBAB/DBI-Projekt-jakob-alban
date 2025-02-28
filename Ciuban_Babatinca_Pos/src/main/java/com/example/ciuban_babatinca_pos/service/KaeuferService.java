package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import com.example.ciuban_babatinca_pos.persistence.KaeuferRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}
