package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageCreateCommand;
import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageUpdateAufsichtCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.persistence.GarageRepository;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import jakarta.persistence.EntityNotFoundException;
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
    private @Mock ApiKeyService apiKeyService;
    private GarageService garageService;
    private MeterRegistry meterRegistry;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        garageService = new GarageService(garageRepository, mitarbeiterRepository, apiKeyService, meterRegistry);
    }

    @Test
    void can_create_garage_with_valid_api_key() {
        var command = new GarageCreateCommand("Bezeichnung", 1, new Adresse("Wien", "1000", "Waltenhofengasse", "5"), 99L);
        var aufsicht = new Mitarbeiter("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        aufsicht.setId(new Person.PersonId(99L));
        var garage = new Garage();

        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid-api-key"));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(aufsicht));
        when(garageRepository.save(any(Garage.class))).thenReturn(garage);

        var result = garageService.createGarage("valid-api-key", command);
        assertThat(result).isNotNull();
    }

    @Test
    void createGarage_should_throw_SecurityException_when_invalid_api_key() {
        var command = new GarageCreateCommand("Bezeichnung", 1, new Adresse("Wien", "1000", "Waltenhofengasse", "5"), 99L);

        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> garageService.createGarage("invalid-api-key", command));
    }

    @Test
    void createGarage_should_throw_ServiceException_when_save_fails() {
        var command = new GarageCreateCommand("Bezeichnung", 1, new Adresse("Wien", "1000", "Waltenhofengasse", "5"), 99L);
        var aufsicht = new Mitarbeiter("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        aufsicht.setId(new Person.PersonId(99L));

        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid-api-key"));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(aufsicht));
        when(garageRepository.save(any(Garage.class))).thenThrow(new RuntimeException("Fehler beim Speichern"));

        assertThrows(ServiceException.class, () -> garageService.createGarage("valid-api-key", command));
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
    void can_update_garage_mitarbeiter_with_valid_api_key() {
        var command = new GarageUpdateAufsichtCommand(1L, 99L);
        var garage = new Garage();
        var mitarbeiter = new Mitarbeiter();

        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid-api-key"));
        when(garageRepository.findById(any())).thenReturn(Optional.of(garage));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));
        when(garageRepository.save(any(Garage.class))).thenReturn(garage);

        var result = garageService.updateGaragemitarbeiter("valid-api-key", command);
        assertThat(result.getAufsicht()).isEqualTo(mitarbeiter);
    }

    @Test
    void updateGarage_should_throw_SecurityException_when_invalid_api_key() {
        var command = new GarageUpdateAufsichtCommand(1L, 99L);

        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> garageService.updateGaragemitarbeiter("invalid-api-key", command));
    }

    @Test
    void updateGarage_should_throw_EntityNotFoundException_when_garage_not_found() {
        var command = new GarageUpdateAufsichtCommand(1L, 99L);

        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid-api-key"));
        when(garageRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> garageService.updateGaragemitarbeiter("valid-api-key", command));
    }


    @Test
    void updateGarage_should_throw_ServiceException_when_mitarbeiter_not_found() {
        var command = new GarageUpdateAufsichtCommand(1L, 99L);
        var garage = new Garage();

        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid-api-key"));
        when(garageRepository.findById(any())).thenReturn(Optional.of(garage));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> garageService.updateGaragemitarbeiter("valid-api-key", command));
    }

    @Test
    void deleteGarage_should_throw_SecurityException_when_invalid_api_key() {
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> garageService.deleteGarage("invalid-api-key", 1L));
    }

    @Test
    void deleteGarage_should_throw_EntityNotFoundException_when_garage_not_found() {
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid-api-key"));
        when(garageRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> garageService.deleteGarage("valid-api-key", 1L));
    }


    @Test
    void deleteGarage_should_delete_garage_when_found() {
        var garage = new Garage();
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid-api-key"));
        when(garageRepository.findById(any())).thenReturn(Optional.of(garage));

        garageService.deleteGarage("valid-api-key", 1L);

        verify(garageRepository, times(1)).delete(garage);
    }
}
