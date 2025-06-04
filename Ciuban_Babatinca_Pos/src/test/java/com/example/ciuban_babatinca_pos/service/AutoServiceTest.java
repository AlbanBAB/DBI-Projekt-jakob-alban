package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.AutoCommands.*;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.foundation.JavaTimeFactory;
import com.example.ciuban_babatinca_pos.persistence.AutoRepository;
import com.example.ciuban_babatinca_pos.persistence.KaeuferRepository;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.hibernate.service.spi.ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutoServiceTest {

    private @Mock AutoRepository autoRepository;
    private @Mock JavaTimeFactory javaTimeFactory;
    private @Mock KaeuferRepository kaeuferRepository;
    private @Mock ApiKeyService apiKeyService;
    private AutoService autoService;
    private MeterRegistry meterRegistry;

    @BeforeEach
    void SetUp() {
        meterRegistry = new SimpleMeterRegistry();
        autoService = new AutoService(autoRepository, kaeuferRepository, javaTimeFactory, apiKeyService,meterRegistry);
    }

    @Test
    void can_create_auto_with_existing_kaeufer() {
        var command = new AutoCreateCommand("W123455", "Rot", 1, new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK), 99L);
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        kaeufer.setId(new Person.PersonId(99L));
        var auto = new Auto();
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid"));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(javaTimeFactory.getFutureDate(2)).thenReturn(LocalDate.now().plusYears(2));
        when(autoRepository.save(any(Auto.class))).thenReturn(auto);

        var result = autoService.createAuto("valid-key", command);

        assertThat(result).isNotNull();
    }

    @Test
    void createAuto_should_throw_SecurityException_when_api_key_invalid() {
        var command = new AutoCreateCommand("W123455", "Rot", 1, new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK), 99L);
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> autoService.createAuto("invalid-key", command));
    }

    @Test
    void createAuto_should_throw_ServiceException_when_kaeufer_not_found() {
        var command = new AutoCreateCommand("W123455", "Rot", 1, new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK), 99L);
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid"));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> autoService.createAuto("valid-key", command));
    }


    @Test
    void createAuto_should_throw_ServiceException_when_save_fails() {
        var command = new AutoCreateCommand("W123455", "Rot", 1, new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK), 99L);
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        kaeufer.setId(new Person.PersonId(99L));
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid"));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(autoRepository.save(any(Auto.class))).thenThrow(new RuntimeException("Fehler beim Speichern"));

        assertThrows(ServiceException.class, () -> autoService.createAuto("valid-key", command));
    }

    @Test
    void can_update_auto_farbe() {
        var command = new AutoUpdateFarbeCommand(1L, "Blau");
        var auto = new Auto();
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid"));
        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));
        when(autoRepository.save(any(Auto.class))).thenReturn(auto);

        var result = autoService.updateAutoFarbe("valid-key", command);

        assertThat(result.getFarbe()).isEqualTo("Blau");
    }

    @Test
    void updateAutoFarbe_should_throw_SecurityException_when_api_key_invalid() {
        var command = new AutoUpdateFarbeCommand(1L, "Blau");
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> autoService.updateAutoFarbe("invalid-key", command));
    }

    @Test
    void updateAutoFarbe_should_throw_EntityNotFoundException_when_auto_not_found() {
        var command = new AutoUpdateFarbeCommand(1L, "Blau");
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid"));
        when(autoRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> autoService.updateAutoFarbe("valid-key", command));
    }


    @Test
    void can_update_auto_vorbesitzer() {
        var command = new AutoUpdateVorbesitzerCommand(1L, 2);
        var auto = new Auto();
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid"));
        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));
        when(autoRepository.save(any(Auto.class))).thenReturn(auto);

        var result = autoService.updateAutoVorbesitzer("valid-key", command);

        assertThat(result.getVorbesitzer()).isEqualTo(2);
    }

    @Test
    void updateAutoVorbesitzer_should_throw_SecurityException_when_api_key_invalid() {
        var command = new AutoUpdateVorbesitzerCommand(1L, 2);
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> autoService.updateAutoVorbesitzer("invalid-key", command));
    }

    @Test
    void updateAutoVorbesitzer_should_throw_EntityNotFoundException_when_auto_not_found() {
        var command = new AutoUpdateVorbesitzerCommand(1L, 2);
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid"));
        when(autoRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> autoService.updateAutoVorbesitzer("valid-key", command));
    }


    @Test
    void can_delete_auto() {
        var auto = new Auto();
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid"));
        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));
        doNothing().when(autoRepository).delete(any(Auto.class));

        autoService.deleteAuto("valid-key", 1L);

        verify(autoRepository, times(1)).delete(auto);
    }

    @Test
    void deleteAuto_should_throw_RuntimeException_when_auto_not_found() {
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("valid"));
        when(autoRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> autoService.deleteAuto("valid-key", 1L));
    }

    @Test
    void deleteAuto_should_throw_SecurityException_when_api_key_invalid() {
        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> autoService.deleteAuto("invalid-key", 1L));
    }

    @Test
    void can_get_all_autos() {
        var autos = List.of(new Auto(), new Auto());
        when(autoRepository.findAll()).thenReturn(autos);

        var result = autoService.getAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void can_get_auto_by_id() {
        var auto = new Auto();
        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));

        var result = autoService.getAuto(1L);

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(auto);
    }

    @Test
    void getAuto_should_throw_EntityNotFoundException_when_auto_not_found() {
        when(autoRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> autoService.getAuto(1L));
    }

}
