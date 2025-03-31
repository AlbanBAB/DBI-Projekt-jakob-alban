package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.MitarbeiterTyp;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
import org.hibernate.service.spi.ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assumptions.assumeThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class MitarbeiterServiceTest {

    private @Mock MitarbeiterRepository mitarbeiterRepository;
    private MitarbeiterService mitarbeiterService;

    @BeforeEach
    void setUp() {
        assumeThat(mitarbeiterRepository).isNotNull();
        mitarbeiterService = new MitarbeiterService(mitarbeiterRepository);
    }

    @Test
    void can_create_Mitarbeiter() {

        var vorname = "Alban";
        var nachname = "Babatinca";
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("alban@gmail.com");
        var mitarbeiterTyp = MitarbeiterTyp.MANAGER;
        var mitarbeiter = new Mitarbeiter(vorname, nachname, telefonnummer, email, mitarbeiterTyp);

        when(mitarbeiterRepository.save(any(Mitarbeiter.class))).thenReturn(mitarbeiter);


        var result = mitarbeiterService.createMitarbeiter(vorname, nachname, telefonnummer, email, mitarbeiterTyp);
        assertThat(result).isNotNull();
        assertThat(result.getVorname()).isEqualTo(vorname);
        assertThat(result.getNachname()).isEqualTo(nachname);
        assertThat(result.getTelefonnummer()).isEqualTo(telefonnummer);
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getMitarbeiterTyp()).isEqualTo(mitarbeiterTyp);
    }


    @Test
    void createMitarbeiter_should_throw_ServiceException_when_save_fails() {
        var vorname = "Alban";
        var nachname = "Babatinca";
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("alban@gmail.com");
        var mitarbeiterTyp = MitarbeiterTyp.MANAGER;

        when(mitarbeiterRepository.save(any(Mitarbeiter.class))).thenThrow(new RuntimeException("Fehler beim Speichern"));

        assertThrows(ServiceException.class, () -> {
            mitarbeiterService.createMitarbeiter(vorname, nachname, telefonnummer, email, mitarbeiterTyp);
        });
    }

    @Test
    void can_get_all_mitarbeiter() {
        var mitarbeiter1 = new Mitarbeiter();
        var mitarbeiter2 = new Mitarbeiter();
        when(mitarbeiterRepository.findAll()).thenReturn(List.of(mitarbeiter1, mitarbeiter2));

        var result = mitarbeiterService.getAll();

        assertThat(result).hasSize(2).contains(mitarbeiter1, mitarbeiter2);
    }


    @Test
    void can_get_mitarbeiter_by_id() {
        var mitarbeiter = new Mitarbeiter();
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));

        var result = mitarbeiterService.getMitarbeiter(1L);

        assertThat(result).isPresent().contains(mitarbeiter);
    }

    @Test
    void can_update_mitarbeiter_email() {
        var mitarbeiter = new Mitarbeiter();
        var email = new Email("neueemail@gmail.com");
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));
        when(mitarbeiterRepository.save(any(Mitarbeiter.class))).thenReturn(mitarbeiter);

        var result = mitarbeiterService.updateMitarbeiteremail(1L, email);

        assertThat(result.getEmail()).isEqualTo(email);
    }


    @Test
    void updateMitarbeiteremail_should_throw_ServiceException_when_not_found() {
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> {
            mitarbeiterService.updateMitarbeiteremail(1L, new Email("neueemail@gmail.com"));
        });
    }


    @Test
    void can_update_mitarbeiter_telefonnummer() {
        var mitarbeiter = new Mitarbeiter();
        var tel = new Telefonnummer("+430123456789");
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));
        when(mitarbeiterRepository.save(any(Mitarbeiter.class))).thenReturn(mitarbeiter);

        var result = mitarbeiterService.updateMitarbeitertel(1L, tel);

        assertThat(result.getTelefonnummer()).isEqualTo(tel);
    }

    @Test
    void updateMitarbeitertelefonnummer_should_throw_ServiceException_when_not_found() {
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> {
            mitarbeiterService.updateMitarbeitertel(1L, new Telefonnummer("+430123456789"));
        });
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

        assertThrows(ServiceException.class, () -> {
            mitarbeiterService.deleteMitarbeiter(1L);
        });
    }


}