package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.Auto;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Kennzeichen;
import com.example.ciuban_babatinca_pos.domain.Modell;
import com.example.ciuban_babatinca_pos.dtos.AutoDto;
import com.example.ciuban_babatinca_pos.foundation.Base58;
import com.example.ciuban_babatinca_pos.foundation.JavaTimeFactory;
import com.example.ciuban_babatinca_pos.persistence.AutoRepository;
import com.example.ciuban_babatinca_pos.persistence.KaeuferRepository;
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
    private final JavaTimeFactory javaTimeFactory;

   // private final Base58 base58;

    @Transactional
    public Auto createAuto(Kennzeichen kennzeichen, String farbe, int vorbesitzer, Modell modell, Kaeufer kaeufer) {
        Auto auto = new Auto();
        auto.setKennzeichen(kennzeichen);
        auto.setGarantie(javaTimeFactory.getFutureDate(2));
        auto.setFarbe(farbe);
        auto.setVorbesitzer(vorbesitzer);
        auto.setModell(modell);
        auto.setBesitzer(kaeufer);

        try{
            return autoRepository.save(auto);
        }
        catch(Exception e){
            throw new ServiceException("Fehler beim Speichern des Autos", e);
        }
    }

    @Transactional(readOnly = false)
    public void updateAuto(String Key,String name, boolean restricted) {

    }


    public List<Auto> getAll() {
        return autoRepository.findAll();
    }

    public Optional<Auto> getAuto(Long autoId) {
        return autoRepository.findById(new Auto.AutoId(autoId));
    }
}
