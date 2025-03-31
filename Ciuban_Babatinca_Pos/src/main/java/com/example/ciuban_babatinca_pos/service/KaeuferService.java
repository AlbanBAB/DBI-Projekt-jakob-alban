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


    @Transactional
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


    public Kaeufer updateKaeuferemail(Long id, Email email){
        Optional<Kaeufer> optionalkaufer = kaeuferRepository.findById(new Kaeufer.PersonId(id));
        if(optionalkaufer.isPresent()){
            Kaeufer kaeufer = optionalkaufer.get();
            kaeufer.setEmail(email);
            return kaeuferRepository.save(kaeufer);
        }else{
            throw new ServiceException("Kaeufer konnte nicht gefunden werden");
        }
    }

    public Kaeufer updateKaeuferTel(Long id, Telefonnummer tel){
        Optional<Kaeufer> optionalkaufer = kaeuferRepository.findById(new Kaeufer.PersonId(id));
        if(optionalkaufer.isPresent()){
            Kaeufer kaeufer = optionalkaufer.get();
            kaeufer.setTelefonnummer(tel);
            return kaeuferRepository.save(kaeufer);
        }else{
            throw new ServiceException("Kaeufer konnte nicht gefunden werden");
        }
    }

    public Kaeufer updateKaeuferAdr(Long id, Adresse adresse){
        Optional<Kaeufer> optionalkaufer = kaeuferRepository.findById(new Kaeufer.PersonId(id));
        if(optionalkaufer.isPresent()){
            Kaeufer kaeufer = optionalkaufer.get();
            kaeufer.setAdresse(adresse);
            return kaeuferRepository.save(kaeufer);
        }else{
            throw new ServiceException("Kaeufer konnte nicht gefunden werden");
        }
    }

    public void deleteKaeufer(Long kaeuferId){
        Optional<Kaeufer> kaeufer = kaeuferRepository.findById(new Kaeufer.PersonId(kaeuferId));
        if(kaeufer.isPresent()){
            kaeuferRepository.delete(kaeufer.get());
        }else{
            throw new ServiceException("Kaeufer nicht gefunden werden");
        }
    }
}
