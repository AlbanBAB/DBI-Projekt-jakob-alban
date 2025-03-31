package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.dtos.AutoDto;
import com.example.ciuban_babatinca_pos.foundation.Base58;
import com.example.ciuban_babatinca_pos.foundation.JavaTimeFactory;
import com.example.ciuban_babatinca_pos.persistence.AutoRepository;
import com.example.ciuban_babatinca_pos.persistence.KaeuferRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Service
@Transactional(readOnly = true)
public class AutoService {
    private final AutoRepository autoRepository;
    private final KaeuferRepository kaeuferRepository;
    private final JavaTimeFactory javaTimeFactory;

   private final Base58 base58 = new Base58();

    @Transactional
    public Auto createAuto(Kennzeichen kennzeichen, String farbe, int vorbesitzer, Modell modell, Long kaeuferId) {
        Auto auto = new Auto();
        auto.setKennzeichen(kennzeichen);
        auto.setGarantie(javaTimeFactory.getFutureDate(2));
        auto.setFarbe(farbe);
        auto.setVorbesitzer(vorbesitzer);
        auto.setModell(modell);

        // Kaeufer anhand der kaeuferId aus dem Repository laden
        Kaeufer kaeufer = kaeuferRepository.findById(new Person.PersonId(kaeuferId))
                .orElseThrow(() -> new EntityNotFoundException("Käufer mit ID " + kaeuferId + " nicht gefunden"));
        auto.setBesitzer(kaeufer);

        try {
            return autoRepository.save(auto);
        } catch (Exception e) {
            throw new ServiceException("Fehler beim Speichern des Autos", e);
        }
    }





    public List<Auto> getAll() {
        return autoRepository.findAll();
    }

    public Optional<Auto> getAuto(Long autoId) {
        return autoRepository.findById(new Auto.AutoId(autoId));
    }

    @Transactional(readOnly=false)
    public Auto updateAutofarbe(Long Id, String neueFarbe){
        Optional<Auto> optionalAuto = autoRepository.findById(new Auto.AutoId(Id));
        if(optionalAuto.isPresent()){
            Auto auto = optionalAuto.get();
            auto.setFarbe(neueFarbe);
            return autoRepository.save(auto);
        }else
        {
            throw new ServiceException("Auto nicht gefunden");
        }

    }


    @Transactional(readOnly=false)
    public Auto updateAutovorbesitzer(Long Id, int neueVorbesitzer){
        Optional<Auto> optionalAuto = autoRepository.findById(new Auto.AutoId(Id));
        if(optionalAuto.isPresent()){
            Auto auto = optionalAuto.get();
            auto.setVorbesitzer(neueVorbesitzer);
            return autoRepository.save(auto);
        }else
        {
            throw new ServiceException("Auto nicht gefunden");
        }

    }


    @Transactional
    public void deleteAuto(Long id) {
        Optional<Auto> optionalAuto = autoRepository.findById(new Auto.AutoId(id));
        if (optionalAuto.isPresent()) {
            autoRepository.delete(optionalAuto.get());
        } else {
            throw new RuntimeException("Auto mit ID " + id + " nicht gefunden");
        }
    }
}
