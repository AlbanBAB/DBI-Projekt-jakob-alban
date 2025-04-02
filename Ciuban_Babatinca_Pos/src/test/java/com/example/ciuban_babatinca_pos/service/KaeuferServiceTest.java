package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.*;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.persistence.KaeuferRepository;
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
    private KaeuferService kaeuferService;

    @BeforeEach
    void setUp() {
        kaeuferService = new KaeuferService(kaeuferRepository);
    }

    @Test
    void can_create_kaeufer() {
        var command = new KaeuferCreateCommand("Alban", "Babatinca", new Telefonnummer("+430123456789"), new Email("alban@gmail.com"), new Adresse("Wien", "1000", "Waltenhofengasse", "5"));
        var kaeufer = new Kaeufer(command.vorname(), command.nachname(), command.tel(), command.email(), command.adresse());

        when(kaeuferRepository.save(any(Kaeufer.class))).thenReturn(kaeufer);

        var result = kaeuferService.createKaeufer(command);
        assertThat(result).isNotNull();
        assertThat(result.getVorname()).isEqualTo(command.vorname());
    }

    @Test
    void createKaeufer_should_throw_ServiceException_when_save_fails() {
        var command = new KaeuferCreateCommand("Alban", "Babatinca", new Telefonnummer("+430123456789"), new Email("alban@gmail.com"), new Adresse("Wien", "1000", "Waltenhofengasse", "5"));

        when(kaeuferRepository.save(any(Kaeufer.class))).thenThrow(new RuntimeException("Fehler beim Speichern"));

        assertThrows(ServiceException.class, () -> kaeuferService.createKaeufer(command));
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
        var kaeufer = new Kaeufer();
        var command = new KaeuferUpdateEmailCommand(1L, new Email("neueemail@gmail.com"));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(kaeuferRepository.save(any(Kaeufer.class))).thenReturn(kaeufer);

        var result = kaeuferService.updateKaeuferEmail(command);
        assertThat(result.getEmail()).isEqualTo(command.email());
    }

    @Test
    void updateKaeuferEmail_should_throw_ServiceException_when_not_found() {
        var command = new KaeuferUpdateEmailCommand(1L, new Email("neueemail@gmail.com"));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> kaeuferService.updateKaeuferEmail(command));
    }

    @Test
    void can_delete_kaeufer() {
        var kaeufer = new Kaeufer();
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        doNothing().when(kaeuferRepository).delete(any(Kaeufer.class));

        kaeuferService.deleteKaeufer(1L);
        verify(kaeuferRepository, times(1)).delete(kaeufer);
    }

    @Test
    void deleteKaeufer_should_throw_ServiceException_when_not_found() {
        when(kaeuferRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> kaeuferService.deleteKaeufer(1L));
    }
}
