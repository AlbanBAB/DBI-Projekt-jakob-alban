package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.*;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.persistence.KaeuferRepository;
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
class KaeuferServiceTest {

    private @Mock KaeuferRepository kaeuferRepository;
    private @Mock ApiKeyService apiKeyService;
    private KaeuferService kaeuferService;
    private MeterRegistry meterRegistry;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        kaeuferService = new KaeuferService(kaeuferRepository, apiKeyService, meterRegistry);
    }

    @Test
    void can_create_kaeufer() {
        String apiKey = "validApiKey";
        var command = new KaeuferCreateCommand("Alban", "Babatinca", "+430123456789", "alban@gmail.com", new Adresse("Wien", "1000", "Waltenhofengasse", "5"));
        var kaeufer = new Kaeufer(command.vorname(), command.nachname(), new Telefonnummer(command.tel()), new Email(command.email()), command.adresse());

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(kaeuferRepository.save(any(Kaeufer.class))).thenReturn(kaeufer);

        var result = kaeuferService.createKaeufer(apiKey, command);
        assertThat(result).isNotNull();
        assertThat(result.getVorname()).isEqualTo(command.vorname());
    }

    @Test
    void createKaeufer_should_throw_SecurityException_when_invalid_api_key() {
        String apiKey = "invalidApiKey";
        var command = new KaeuferCreateCommand("Alban", "Babatinca","+430123456789","alban@gmail.com", new Adresse("Wien", "1000", "Waltenhofengasse", "5"));

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> kaeuferService.createKaeufer(apiKey, command));
    }

    @Test
    void createKaeufer_should_throw_ServiceException_when_save_fails() {
        String apiKey = "validApiKey";
        var command = new KaeuferCreateCommand("Alban", "Babatinca","+430123456789", "alban@gmail.com", new Adresse("Wien", "1000", "Waltenhofengasse", "5"));

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(kaeuferRepository.save(any(Kaeufer.class))).thenThrow(new RuntimeException("Fehler beim Speichern"));

        assertThrows(ServiceException.class, () -> kaeuferService.createKaeufer(apiKey, command));
    }

    @Test
    void can_get_all_kaeufer() {
        var kaeufer1 = new Kaeufer();
        var kaeufer2 = new Kaeufer();
        when(kaeuferRepository.findAll()).thenReturn(List.of(kaeufer1, kaeufer2));

        var result = kaeuferService.getAll();
        assertThat(result).hasSize(2).contains(kaeufer1, kaeufer2);
    }

    @Test
    void can_get_kaeufer_by_id() {
        var kaeufer = new Kaeufer();
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));

        var result = kaeuferService.getKaeufer(1L);
        assertThat(result).isPresent().contains(kaeufer);
    }

    @Test
    void can_update_kaeufer_email() {
        String apiKey = "validApiKey";
        var kaeufer = new Kaeufer();
        var command = new KaeuferUpdateEmailCommand(1L,"neueemail@gmail.com");

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(kaeuferRepository.save(any(Kaeufer.class))).thenReturn(kaeufer);

        var result = kaeuferService.updateKaeuferEmail(apiKey, command);
        assertThat(result.getEmail()).isEqualTo(new Email(command.email()));
    }



    @Test
    void updateKaeuferEmail_should_throw_EntityNotFoundException_when_not_found() {
        String apiKey = "validApiKey";
        var command = new KaeuferUpdateEmailCommand(1L,"neueemail@gmail.com");
        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> kaeuferService.updateKaeuferEmail(apiKey, command));
    }


    @Test
    void can_update_kaeufer_adresse() {
        String apiKey = "validApiKey";
        var kaeufer = new Kaeufer();
        Adresse adresse = new Adresse("Wien", "1000", "Waltenhofengasse", "5");
        var command = new KaeuferUpdateAdresseCommand(1L,adresse);

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(kaeuferRepository.save(any(Kaeufer.class))).thenReturn(kaeufer);

        var result = kaeuferService.updateKaeuferAdresse(apiKey, command);
        assertThat(result.getAdresse()).isEqualTo(adresse);
    }

    @Test
    void updateKaeuferAdresse_should_throw_EntityNotFoundException_when_not_found() {
        String apiKey = "validApiKey";
        var command = new KaeuferUpdateAdresseCommand(1L,new Adresse("Wien", "1000", "Waltenhofengasse", "5"));
        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> kaeuferService.updateKaeuferAdresse(apiKey, command));
    }


    @Test
    void can_update_kaeufer_tel() {
        String apiKey = "validApiKey";
        var kaeufer = new Kaeufer();
        var command = new KaeuferUpdateTelCommand(1L,"+430987654321");

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(kaeuferRepository.save(any(Kaeufer.class))).thenReturn(kaeufer);

        var result = kaeuferService.updateKaeuferTel(apiKey, command);
        assertThat(result.getTelefonnummer()).isEqualTo(new Telefonnummer(command.tel()));
    }

    @Test
    void can_delete_kaeufer() {
        String apiKey = "validApiKey";
        var kaeufer = new Kaeufer();
        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        doNothing().when(kaeuferRepository).delete(any(Kaeufer.class));

        kaeuferService.deleteKaeufer(apiKey, 1L);
        verify(kaeuferRepository, times(1)).delete(kaeufer);
    }

    @Test
    void deleteKaeufer_should_throw_EntityNotFoundException_when_not_found() {
        String apiKey = "validApiKey";
        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> kaeuferService.deleteKaeufer(apiKey, 1L));
    }


    @Test
    void deleteKaeufer_should_throw_SecurityException_when_invalid_api_key() {
        String apiKey = "invalidApiKey";
        var kaeufer = new Kaeufer();
        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> kaeuferService.deleteKaeufer(apiKey, 1L));
    }
}
