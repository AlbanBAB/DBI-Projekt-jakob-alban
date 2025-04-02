package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterCreateCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateTelCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
import org.hibernate.service.spi.ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MitarbeiterServiceTest {

    @Mock
    private MitarbeiterRepository mitarbeiterRepository;
    private MitarbeiterService mitarbeiterService;

    @BeforeEach
    void setUp() {
        mitarbeiterService = new MitarbeiterService(mitarbeiterRepository);
    }

    @Test
    void can_create_Mitarbeiter() {
        var command = new MitarbeiterCreateCommand("Alban", "Babatinca", new Telefonnummer("+430123456789"), new Email("alban@gmail.com"), MitarbeiterTyp.MANAGER);
        var mitarbeiter = new Mitarbeiter(command.vorname(), command.nachname(), command.tel(), command.email(), command.typ());

        when(mitarbeiterRepository.save(any(Mitarbeiter.class))).thenReturn(mitarbeiter);

        var result = mitarbeiterService.createMitarbeiter(command);
        assertThat(result).isNotNull();
        assertThat(result.getVorname()).isEqualTo(command.vorname());
        assertThat(result.getNachname()).isEqualTo(command.nachname());
        assertThat(result.getTelefonnummer()).isEqualTo(command.tel());
        assertThat(result.getEmail()).isEqualTo(command.email());
        assertThat(result.getMitarbeiterTyp()).isEqualTo(command.typ());
    }

    @Test
    void createMitarbeiter_should_throw_ServiceException_when_save_fails() {
        var command = new MitarbeiterCreateCommand("Alban", "Babatinca", new Telefonnummer("+430123456789"), new Email("alban@gmail.com"), MitarbeiterTyp.MANAGER);
        when(mitarbeiterRepository.save(any(Mitarbeiter.class))).thenThrow(new RuntimeException("Fehler beim Speichern"));
        assertThrows(ServiceException.class, () -> mitarbeiterService.createMitarbeiter(command));
    }

    @Test
    void can_update_mitarbeiter_email() {
        var command = new MitarbeiterUpdateEmailCommand(1L, new Email("neueemail@gmail.com"));
        var mitarbeiter = new Mitarbeiter();
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));
        when(mitarbeiterRepository.save(any(Mitarbeiter.class))).thenReturn(mitarbeiter);

        var result = mitarbeiterService.updateMitarbeiterEmail(command);
        assertThat(result.getEmail()).isEqualTo(command.email());
    }

    @Test
    void updateMitarbeiteremail_should_throw_ServiceException_when_not_found() {
        var command = new MitarbeiterUpdateEmailCommand(1L, new Email("neueemail@gmail.com"));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(ServiceException.class, () -> mitarbeiterService.updateMitarbeiterEmail(command));
    }

    @Test
    void can_update_mitarbeiter_telefonnummer() {
        var command = new MitarbeiterUpdateTelCommand(1L, new Telefonnummer("+430123456789"));
        var mitarbeiter = new Mitarbeiter();
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));
        when(mitarbeiterRepository.save(any(Mitarbeiter.class))).thenReturn(mitarbeiter);

        var result = mitarbeiterService.updateMitarbeiterTel(command);
        assertThat(result.getTelefonnummer()).isEqualTo(command.tel());
    }

    @Test
    void updateMitarbeitertelefonnummer_should_throw_ServiceException_when_not_found() {
        var command = new MitarbeiterUpdateTelCommand(1L, new Telefonnummer("+430123456789"));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(ServiceException.class, () -> mitarbeiterService.updateMitarbeiterTel(command));
    }

    @Test
    void can_delete_mitarbeiter() {
        var mitarbeiter = new Mitarbeiter();
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));
        doNothing().when(mitarbeiterRepository).delete(any(Mitarbeiter.class));

        mitarbeiterService.deleteMitarbeiter(1L);
        verify(mitarbeiterRepository, times(1)).delete(mitarbeiter);
    }

    @Test
    void deleteMitarbeiter_should_throw_ServiceException_when_not_found() {
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(ServiceException.class, () -> mitarbeiterService.deleteMitarbeiter(1L));
    }
}
