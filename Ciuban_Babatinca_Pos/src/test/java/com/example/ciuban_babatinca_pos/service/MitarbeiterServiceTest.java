package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterCreateCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateTelCommand;
import com.example.ciuban_babatinca_pos.domain.*;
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
class MitarbeiterServiceTest {

    @Mock
    private MitarbeiterRepository mitarbeiterRepository;

    @Mock
    private ApiKeyService apiKeyService;

    private MitarbeiterService mitarbeiterService;
    private MeterRegistry meterRegistry;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        mitarbeiterService = new MitarbeiterService(mitarbeiterRepository, apiKeyService, meterRegistry);
    }

    @Test
    void can_create_mitarbeiter() {
        var apiKey = "validApiKey";
        var command = new MitarbeiterCreateCommand("Alban", "Babatinca", new Telefonnummer("+430123456789"), new Email("alban@gmail.com"), MitarbeiterTyp.MANAGER);
        var mitarbeiter = new Mitarbeiter(command.vorname(), command.nachname(), command.tel(), command.email(), command.typ());

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of(apiKey));
        when(mitarbeiterRepository.save(any(Mitarbeiter.class))).thenReturn(mitarbeiter);

        var result = mitarbeiterService.createMitarbeiter(apiKey, command);

        assertThat(result).isNotNull();
        assertThat(result.getVorname()).isEqualTo(command.vorname());
        assertThat(result.getNachname()).isEqualTo(command.nachname());
        assertThat(result.getTelefonnummer()).isEqualTo(command.tel());
        assertThat(result.getEmail()).isEqualTo(command.email());
        assertThat(result.getMitarbeiterTyp()).isEqualTo(command.typ());
    }

    @Test
    void createMitarbeiter_should_throw_SecurityException_when_invalid_apiKey() {
        var apiKey = "invalidApiKey";
        var command = new MitarbeiterCreateCommand("Alban", "Babatinca", new Telefonnummer("+430123456789"), new Email("alban@gmail.com"), MitarbeiterTyp.MANAGER);

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> mitarbeiterService.createMitarbeiter(apiKey, command));
    }

    @Test
    void createMitarbeiter_should_throw_ServiceException_when_save_fails() {
        var apiKey = "validApiKey";
        var command = new MitarbeiterCreateCommand("Alban", "Babatinca", new Telefonnummer("+430123456789"), new Email("alban@gmail.com"), MitarbeiterTyp.MANAGER);

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of(apiKey));
        when(mitarbeiterRepository.save(any(Mitarbeiter.class))).thenThrow(new RuntimeException("Fehler beim Speichern"));

        assertThrows(ServiceException.class, () -> mitarbeiterService.createMitarbeiter(apiKey, command));
    }

    @Test
    void can_update_mitarbeiter_email() {
        var apiKey = "validApiKey";
        var command = new MitarbeiterUpdateEmailCommand(1L, new Email("neueemail@gmail.com"));
        var mitarbeiter = new Mitarbeiter();

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of(apiKey));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));
        when(mitarbeiterRepository.save(any(Mitarbeiter.class))).thenReturn(mitarbeiter);

        var result = mitarbeiterService.updateMitarbeiterEmail(apiKey, command);
        assertThat(result.getEmail()).isEqualTo(command.email());
    }

    @Test
    void updateMitarbeiterEmail_should_throw_SecurityException_when_invalid_apiKey() {
        var apiKey = "invalidApiKey";
        var command = new MitarbeiterUpdateEmailCommand(1L, new Email("neueemail@gmail.com"));

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> mitarbeiterService.updateMitarbeiterEmail(apiKey, command));
    }

    @Test
    void updateMitarbeiterEmail_should_throw_EntityNotFoundException_when_not_found() {
        var apiKey = "validApiKey";
        var command = new MitarbeiterUpdateEmailCommand(1L, new Email("neueemail@gmail.com"));

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of(apiKey));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> mitarbeiterService.updateMitarbeiterEmail(apiKey, command));
    }


    @Test
    void can_update_mitarbeiter_telefonnummer() {
        var apiKey = "validApiKey";
        var command = new MitarbeiterUpdateTelCommand(1L, new Telefonnummer("+430123456789"));
        var mitarbeiter = new Mitarbeiter();

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of(apiKey));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));
        when(mitarbeiterRepository.save(any(Mitarbeiter.class))).thenReturn(mitarbeiter);

        var result = mitarbeiterService.updateMitarbeiterTel(apiKey, command);
        assertThat(result.getTelefonnummer()).isEqualTo(command.tel());
    }

    @Test
    void updateMitarbeiterTel_should_throw_SecurityException_when_invalid_apiKey() {
        var apiKey = "invalidApiKey";
        var command = new MitarbeiterUpdateTelCommand(1L, new Telefonnummer("+430123456789"));

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> mitarbeiterService.updateMitarbeiterTel(apiKey, command));
    }

    @Test
    void updateMitarbeiterTel_should_throw_EntityNotFoundException_when_not_found() {
        var apiKey = "validApiKey";
        var command = new MitarbeiterUpdateTelCommand(1L, new Telefonnummer("+430123456789"));
        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of(apiKey));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> mitarbeiterService.updateMitarbeiterTel(apiKey, command));
    }



    @Test
    void can_delete_mitarbeiter() {
        var apiKey = "validApiKey";
        var mitarbeiter = new Mitarbeiter();

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of(apiKey));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));
        doNothing().when(mitarbeiterRepository).delete(any(Mitarbeiter.class));

        mitarbeiterService.deleteMitarbeiter(apiKey, 1L);
        verify(mitarbeiterRepository, times(1)).delete(mitarbeiter);
    }

    @Test
    void deleteMitarbeiter_should_throw_SecurityException_when_invalid_apiKey() {
        var apiKey = "invalidApiKey";

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> mitarbeiterService.deleteMitarbeiter(apiKey, 1L));
    }

    @Test
    void deleteMitarbeiter_should_throw_EntityNotFoundException_when_not_found() {
        var apiKey = "validApiKey";

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of(apiKey));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> mitarbeiterService.deleteMitarbeiter(apiKey, 1L));
    }

    @Test
    void can_get_all_mitarbeiter() {
        when(mitarbeiterRepository.findAll()).thenReturn(List.of(new Mitarbeiter(), new Mitarbeiter()));

        var result = mitarbeiterService.getAll();
        assertThat(result).hasSize(2);
    }


    @Test
    void can_get_mitarbeiter_by_id() {
        var mitarbeiter = new Mitarbeiter();
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));

        var result = mitarbeiterService.getMitarbeiter(1L);
        assertThat(result).isPresent();
    }

}
