package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.foundation.JavaTimeFactory;
import com.example.ciuban_babatinca_pos.persistence.GarageRepository;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
import org.hibernate.service.spi.ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assumptions.assumeThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class GarageServiceTest {

    private @Mock GarageRepository garageRepository;
    private @Mock MitarbeiterRepository mitarbeiterRepository;
    private GarageService garageService;

    @BeforeEach
    void setUp() {
        assumeThat(garageRepository).isNotNull();
        assumeThat(mitarbeiterRepository).isNotNull();
        garageService = new GarageService(garageRepository, mitarbeiterRepository);

    }


    @Test
    void can_create_garage_with_existing_aufsicht() {
        var bezeichnung = "Bezeichnung";
        var plaetze = 1;
        var adresse = new Adresse("Wien", "1000", "Waltenhofengasse", "5");
        var aufsicht = new Mitarbeiter("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        aufsicht.setId(new Person.PersonId(99L));
        var garage = Garage.builder()
                .bezeichnung(bezeichnung)
                .plaetze(plaetze)
                .adresse(adresse)
                .aufsicht(aufsicht)
                .build();

        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(aufsicht));
        when(garageRepository.save(any(Garage.class))).thenReturn(garage);

        var result = garageService.createGarage(bezeichnung, plaetze, adresse, aufsicht.getId().id());
        assertThat(result).isNotNull();
        assertThat(result.getBezeichnung()).isEqualTo(bezeichnung);
        assertThat(result.getPlaetze()).isEqualTo(plaetze);
        assertThat(result.getAdresse()).isEqualTo(adresse);
        assertThat(result.getAufsicht()).isEqualTo(aufsicht);

    }


    @Test
    void createGarage_should_throw_ServiceException_when_save_fails() {
        // Arrange
        var bezeichnung = "Bezeichnung";
        var plaetze = 1;
        var adresse = new Adresse("Wien", "1000", "Waltenhofengasse", "5");
        var aufsicht = new Mitarbeiter("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        aufsicht.setId(new Person.PersonId(99L));

        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(aufsicht));
        when(garageRepository.save(any(Garage.class))).thenThrow(new RuntimeException("Fehler beim Speichern"));

        // Act & Assert
        assertThrows(ServiceException.class, () -> {
            garageService.createGarage(bezeichnung, plaetze, adresse, aufsicht.getId().id());
        });
    }


    @Test
    void can_get_all_garages() {
        var garage1 = new Garage();
        var garage2 = new Garage();
        when(garageRepository.findAll()).thenReturn(List.of(garage1, garage2));

        var result = garageService.getAll();

        assertThat(result).hasSize(2).contains(garage1, garage2);
    }

    @Test
    void can_get_garage_by_id() {
        var garage = new Garage();
        when(garageRepository.findById(any())).thenReturn(Optional.of(garage));

        var result = garageService.getGarage(1L);

        assertThat(result).isPresent().contains(garage);
    }

    @Test
    void getGarage_should_return_empty_when_not_found() {
        when(garageRepository.findById(any())).thenReturn(Optional.empty());

        var result = garageService.getGarage(1L);

        assertThat(result).isNotPresent();
    }


    @Test
    void can_update_garagemitarbeiter() {
        var garage = new Garage();
        var mitarbeiter = new Mitarbeiter();
        when(garageRepository.findById(any())).thenReturn(Optional.of(garage));
        when(garageRepository.save(any(Garage.class))).thenReturn(garage);

        var result = garageService.updateGaragemitarbeiter(1L, mitarbeiter);

        assertThat(result.getAufsicht()).isEqualTo(mitarbeiter);
    }


    @Test
    void updateGaragemitarbeiter_should_throw_ServiceException_when_not_found() {
        when(garageRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> {
            garageService.updateGaragemitarbeiter(1L, new Mitarbeiter());
        });
    }


    @Test
    void can_delete_garage() {
        var garage = new Garage();
        when(garageRepository.findById(any())).thenReturn(Optional.of(garage));
        doNothing().when(garageRepository).delete(any(Garage.class));

        garageService.deleteGarage(1L);

        verify(garageRepository, times(1)).delete(garage);
    }

    @Test
    void deleteGarage_should_throw_ServiceException_when_not_found() {
        when(garageRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> {
            garageService.deleteGarage(1L);
        });
    }

}