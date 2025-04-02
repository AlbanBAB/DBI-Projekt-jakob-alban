package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageCreateCommand;
import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageUpdateAufsichtCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.persistence.GarageRepository;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
import org.hibernate.service.spi.ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GarageServiceTest {

    private @Mock GarageRepository garageRepository;
    private @Mock MitarbeiterRepository mitarbeiterRepository;
    private GarageService garageService;

    @BeforeEach
    void setUp() {
        garageService = new GarageService(garageRepository, mitarbeiterRepository);
    }

    @Test
    void can_create_garage_with_existing_aufsicht() {
        var command = new GarageCreateCommand("Bezeichnung", 1, new Adresse("Wien", "1000", "Waltenhofengasse", "5"), 99L);
        var aufsicht = new Mitarbeiter("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        aufsicht.setId(new Person.PersonId(99L));
        var garage = new Garage();

        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(aufsicht));
        when(garageRepository.save(any(Garage.class))).thenReturn(garage);

        var result = garageService.createGarage(command);
        assertThat(result).isNotNull();
    }

    @Test
    void createGarage_should_throw_ServiceException_when_save_fails() {
        var command = new GarageCreateCommand("Bezeichnung", 1, new Adresse("Wien", "1000", "Waltenhofengasse", "5"), 99L);
        var aufsicht = new Mitarbeiter("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        aufsicht.setId(new Person.PersonId(99L));

        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(aufsicht));
        when(garageRepository.save(any(Garage.class))).thenThrow(new RuntimeException("Fehler beim Speichern"));

        assertThrows(ServiceException.class, () -> garageService.createGarage(command));
    }

    @Test
    void can_get_all_garages() {
        when(garageRepository.findAll()).thenReturn(List.of(new Garage(), new Garage()));

        var result = garageService.getAll();
        assertThat(result).hasSize(2);
    }

    @Test
    void can_get_garage_by_id() {
        var garage = new Garage();
        when(garageRepository.findById(any())).thenReturn(Optional.of(garage));

        var result = garageService.getGarage(1L);
        assertThat(result).isPresent();
    }

    @Test
    void can_update_garagemitarbeiter() {
        var command = new GarageUpdateAufsichtCommand(1L, 99L);
        var garage = new Garage();
        var mitarbeiter = new Mitarbeiter();

        when(garageRepository.findById(any())).thenReturn(Optional.of(garage));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));
        when(garageRepository.save(any(Garage.class))).thenReturn(garage);

        var result = garageService.updateGaragemitarbeiter(command);
        assertThat(result.getAufsicht()).isEqualTo(mitarbeiter);
    }

    @Test
    void deleteGarage_should_throw_ServiceException_when_not_found() {
        // Mock that the Garage is not found
        when(garageRepository.findById(any())).thenReturn(Optional.empty());

        // Expect ServiceException when trying to delete a non-existent garage
        assertThrows(ServiceException.class, () -> garageService.deleteGarage(1L));
    }

    @Test
    void deleteGarage_should_delete_garage_when_found() {
        var garage = new Garage();
        when(garageRepository.findById(any())).thenReturn(Optional.of(garage));

        garageService.deleteGarage(1L);

        verify(garageRepository, times(1)).delete(garage);
    }
}
