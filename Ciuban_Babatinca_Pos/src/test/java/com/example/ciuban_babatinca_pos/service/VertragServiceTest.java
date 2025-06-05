package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.PersonCommands.PersonUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.VertragCommands.*;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.persistence.*;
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
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VertragServiceTest {

    private @Mock VertragRepository vertragRepository;
    private @Mock AutoRepository autoRepository;
    private @Mock KaeuferRepository kaeuferRepository;
    private @Mock MitarbeiterRepository mitarbeiterRepository;
    private @Mock ApiKeyService apiKeyService;
    private VertragService vertragService;
    private MeterRegistry meterRegistry;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        vertragService = new VertragService(vertragRepository, mitarbeiterRepository, kaeuferRepository, autoRepository, apiKeyService,meterRegistry);
    }

    @Test
    void can_create_vertrag_with_existing_entities() {
        var autoId = 10L;
        var kaeuferId = 30L;
        var mitarbeiterId = 20L;

        var command = new VertragCreateCommand(autoId, kaeuferId, mitarbeiterId);

        var auto = new Auto();
        auto.setAutoId(new Auto.AutoId(autoId));
        var kaeufer = new Kaeufer();
        kaeufer.setId(new Person.PersonId(kaeuferId));
        var mitarbeiter = new Mitarbeiter();
        mitarbeiter.setId(new Person.PersonId(mitarbeiterId));

        var vertrag = new Vertrag();
        vertrag.setAuto(auto);
        vertrag.setKaeufer(kaeufer);
        vertrag.setVerkaeufer(mitarbeiter);

        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("validApiKey"));
        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));
        when(vertragRepository.save(any(Vertrag.class))).thenReturn(vertrag);

        var result = vertragService.createVertrag("validApiKey", command);

        assertThat(result).isNotNull();
        assertThat(result.getAuto()).isEqualTo(auto);
        assertThat(result.getKaeufer()).isEqualTo(kaeufer);
        assertThat(result.getVerkaeufer()).isEqualTo(mitarbeiter);
    }

    @Test
    void createVertrag_should_throw_SecurityException_when_apiKey_invalid() {
        var command = new VertragCreateCommand(10L, 30L, 20L);

        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> vertragService.createVertrag("invalidApiKey", command));
    }

    @Test
    void createVertrag_should_throw_ServiceException_when_kaeufer_not_found() {
        var command = new VertragCreateCommand(10L, 40L, 20L);

        var auto = new Auto();
        auto.setAutoId(new Auto.AutoId(10L));

        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("validApiKey"));
        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.empty()); // Kaeufer nicht gefunden!

        assertThrows(ServiceException.class, () -> vertragService.createVertrag("validApiKey", command));
    }




    @Test
    void createVertrag_should_throw_ServiceException_when_mitarbeiter_not_found() {
        var command = new VertragCreateCommand(10L, 30L, 20L);

        var auto = new Auto();
        auto.setAutoId(new Auto.AutoId(10L));

        var kaeufer = new Kaeufer();
        kaeufer.setId(new Person.PersonId(30L));

        when(apiKeyService.validateApiKey(any())).thenReturn(Optional.of("validApiKey"));
        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> vertragService.createVertrag("validApiKey", command));
    }


    @Test
    void can_get_all_vertraege() {
        var vertrag1 = new Vertrag();
        var vertrag2 = new Vertrag();
        when(vertragRepository.findAll()).thenReturn(List.of(vertrag1, vertrag2));

        var result = vertragService.getAll();

        assertThat(result).hasSize(2).contains(vertrag1, vertrag2);
    }

    @Test
    void can_get_vertrag_by_id() {
        var vertrag = new Vertrag();
        when(vertragRepository.findById(any())).thenReturn(Optional.of(vertrag));

        var result = vertragService.getVertrag(1L);

        assertThat(result).isPresent().contains(vertrag);
    }

    @Test
    void getVertrag_should_throw_EntityNotFoundException_when_not_found() {
        when(vertragRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> vertragService.getVertrag(1L));
    }

    @Test
    void can_update_vertrag_kaeufer() {
        var vertrag = new Vertrag();
        var neuerKaeufer = new Kaeufer();
        neuerKaeufer.setId(new Person.PersonId(30L));

        var command = new VertragUpdateKaeuferCommand(1L, neuerKaeufer.getId().id());

        when(apiKeyService.validateApiKey("validApiKey")).thenReturn(Optional.of("validApiKey"));

        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(neuerKaeufer));
        when(vertragRepository.findById(any())).thenReturn(Optional.of(vertrag));
        when(vertragRepository.save(any(Vertrag.class))).thenReturn(vertrag);

        var result = vertragService.updateVertragKaeufer("validApiKey", command);

        assertThat(result).isNotNull();
        assertThat(result.getKaeufer()).isEqualTo(neuerKaeufer);
    }


    @Test
    void updateVertragKaeufer_should_throw_EntityNotFoundException_when_not_found() {
        String apiKey = "validApiKey";
        var command = new VertragUpdateKaeuferCommand(1L, 31L);

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(vertragRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> vertragService.updateVertragKaeufer(apiKey, command));
    }


    @Test
    void can_update_vertrag_auto() {
        var vertrag = new Vertrag();
        var auto = new Auto();
        auto.setAutoId(new Auto.AutoId(30L));

        var command = new VertragUpdateAutoCommand(1L, auto.getAutoId().id());

        when(apiKeyService.validateApiKey("validApiKey")).thenReturn(Optional.of("validApiKey"));

        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));
        when(vertragRepository.findById(any())).thenReturn(Optional.of(vertrag));
        when(vertragRepository.save(any(Vertrag.class))).thenReturn(vertrag);

        var result = vertragService.updateVertragAuto("validApiKey", command);

        assertThat(result).isNotNull();
        assertThat(result.getAuto()).isEqualTo(auto);
    }


    @Test
    void updateVertragAuto_should_throw_EntityNotFoundException_when_not_found() {
        String apiKey = "validApiKey";
        var command = new VertragUpdateAutoCommand(1L, 31L);

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(vertragRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> vertragService.updateVertragAuto(apiKey, command));
    }






    @Test
    void can_delete_vertrag() {
        String apiKey = "validApiKey";
        var vertrag = new Vertrag();

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(vertragRepository.findById(any())).thenReturn(Optional.of(vertrag));

        doNothing().when(vertragRepository).delete(any(Vertrag.class));
        vertragService.deleteVertrag(apiKey, 1L);

        verify(vertragRepository, times(1)).delete(vertrag);
    }



    @Test
    void deleteVertrag_should_throw_EntityNotFoundException_when_not_found() {
        String apiKey = "validApiKey";

        when(apiKeyService.validateApiKey(apiKey)).thenReturn(Optional.of("validApiKey"));
        when(vertragRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> vertragService.deleteVertrag(apiKey, 1L));
    }

}
