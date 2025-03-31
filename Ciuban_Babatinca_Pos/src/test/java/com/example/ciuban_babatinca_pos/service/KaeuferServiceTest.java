package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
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
import static org.assertj.core.api.Assumptions.assumeThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class KaeuferServiceTest {

    private @Mock KaeuferRepository kaeuferRepository;
    private KaeuferService kaeuferService;

    @BeforeEach
    void setUp() {
        assumeThat(kaeuferRepository).isNotNull();
        kaeuferService = new KaeuferService(kaeuferRepository);
    }

    @Test
    void can_create_kaeufer() {
        var vorname = "Alban";
        var nachname = "Babatinca";
        var kaeufer = new Kaeufer();
       var telefonnummer = new Telefonnummer("+430123456789");
       var email = new Email("alban@gmail.com");
       var  adresse = new Adresse("Wien","1000","Waltenhofengasse","5");
      kaeufer = new Kaeufer(vorname, nachname,telefonnummer,email,adresse);

      when(kaeuferRepository.save(any(Kaeufer.class))).thenReturn(kaeufer);

      var result = kaeuferService.createKaeufer(vorname,nachname,telefonnummer,email,adresse);
        assertThat(result).isNotNull();
        assertThat(result.getVorname()).isEqualTo(vorname);
        assertThat(result.getNachname()).isEqualTo(nachname);
        assertThat(result.getTelefonnummer()).isEqualTo(telefonnummer);
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getAdresse()).isEqualTo(adresse);
    }

    @Test
    void createKaeufer_should_throw_ServiceException_when_save_fails() {
        var vorname = "Alban";
        var nachname = "Babatinca";
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("alban@gmail.com");
        var adresse = new Adresse("Wien", "1000", "Waltenhofengasse", "5");

        when(kaeuferRepository.save(any(Kaeufer.class))).thenThrow(new RuntimeException("Fehler beim Speichern"));

        assertThrows(ServiceException.class, () -> {
            kaeuferService.createKaeufer(vorname, nachname, telefonnummer, email, adresse);
        });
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
    void getKaeufer_should_return_empty_when_not_found() {
        when(kaeuferRepository.findById(any())).thenReturn(Optional.empty());

        var result = kaeuferService.getKaeufer(1L);

        assertThat(result).isNotPresent();
    }

    @Test
    void can_update_kaeufer_email() {
        var kaeufer = new Kaeufer();
        var email = new Email("neueemail@gmail.com");
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(kaeuferRepository.save(any(Kaeufer.class))).thenReturn(kaeufer);

        var result = kaeuferService.updateKaeuferemail(1L, email);

        assertThat(result.getEmail()).isEqualTo(email);
    }

    @Test
    void updateKaeuferemail_should_throw_ServiceException_when_not_found() {
        when(kaeuferRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> {
            kaeuferService.updateKaeuferemail(1L, new Email("neueemail@gmail.com"));
        });
    }

    @Test
    void can_update_kaeufer_telefonnumer() {
        var kaeufer = new Kaeufer();
        var tel = new Telefonnummer("+430123456789");
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(kaeuferRepository.save(any(Kaeufer.class))).thenReturn(kaeufer);

        var result = kaeuferService.updateKaeuferTel(1L, tel);

        assertThat(result.getTelefonnummer()).isEqualTo(tel);
    }


    @Test
    void updateKaeufertel_should_throw_ServiceException_when_not_found() {
        when(kaeuferRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> {
            kaeuferService.updateKaeuferTel(1L, new Telefonnummer("+430123456789"));
        });
    }


    @Test
    void can_update_kaeufer_adresse() {
        var kaeufer = new Kaeufer();
        var  adresse = new Adresse("Wien","1000","Waltenhofengasse","5");
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(kaeuferRepository.save(any(Kaeufer.class))).thenReturn(kaeufer);

        var result = kaeuferService.updateKaeuferAdr(1L, adresse);

        assertThat(result.getAdresse()).isEqualTo(adresse);
    }


    @Test
    void updateKaeuferadr_should_throw_ServiceException_when_not_found() {
        when(kaeuferRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> {
            kaeuferService.updateKaeuferAdr(1L, new Adresse("Wien","1000","Waltenhofengasse","5"));
        });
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

        assertThrows(ServiceException.class, () -> {
            kaeuferService.deleteKaeufer(1L);
        });
    }

}