package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.foundation.JavaTimeFactory;
import com.example.ciuban_babatinca_pos.persistence.AutoRepository;
import com.example.ciuban_babatinca_pos.persistence.KaeuferRepository;
import org.hibernate.service.spi.ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assumptions.assumeThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class AutoServiceTest {


    private @Mock AutoRepository autoRepository;
    private @Mock JavaTimeFactory javaTimeFactory;
    private @Mock KaeuferRepository kaeuferRepository;
    private AutoService autoService;

    @BeforeEach
    void SetUp() {
        assumeThat(autoRepository).isNotNull();
        assumeThat(javaTimeFactory).isNotNull();
        assumeThat(kaeuferRepository).isNotNull();
        autoService = new AutoService(autoRepository, kaeuferRepository, javaTimeFactory);

    }

    @Test
    void can_create_auto_with_existing_kauefer() {
        // Arrange
        var kennzeichen = new Kennzeichen("W123455");
        var garantie = LocalDate.of(1990, 1, 1);
        var farbe = "Rot";
        var vorbesitzer = 1;
        var modell = new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK); // todo - TestFixtures
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));

        kaeufer.setId(new Person.PersonId(99L));


        var auto = Auto.builder().kennzeichen(kennzeichen)
                .garantie(garantie)
                .farbe(farbe)
                .vorbesitzer(vorbesitzer)
                .modell(modell)
                .besitzer(kaeufer).build();

        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(javaTimeFactory.getFutureDate(2)).thenReturn(garantie);
        when(autoRepository.save(any(Auto.class))).thenReturn(auto);


        var result = autoService.createAuto(kennzeichen, farbe, vorbesitzer, modell, kaeufer.getId().id());
        //assert
        assertThat(result).isNotNull();
        assertThat(result.getFarbe()).isEqualTo(farbe);
        assertThat(result.getVorbesitzer()).isEqualTo(vorbesitzer);
        assertThat(result.getModell()).isEqualTo(modell);
        assertThat(result.getKennzeichen()).isEqualTo(kennzeichen);
        assertThat(result.getBesitzer()).isEqualTo(kaeufer);
    }

    @Test
    void createAuto_should_throw_ServiceException_when_save_fails() {
        // Arrange
        var kennzeichen = new Kennzeichen("W123455");
        var farbe = "Rot";
        var vorbesitzer = 1;
        var modell = new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        kaeufer.setId(new Person.PersonId(99L));

        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(javaTimeFactory.getFutureDate(2)).thenReturn(LocalDate.of(1990, 1, 1));
        when(autoRepository.save(any(Auto.class))).thenThrow(new RuntimeException("Fehler beim Speichern"));

        // Act & Assert
        assertThrows(ServiceException.class, () -> {
            autoService.createAuto(kennzeichen, farbe, vorbesitzer, modell, kaeufer.getId().id());
        });
    }


    @Test
    void can_get_all_autos() {
        // Arrange
        var auto1 = new Auto();
        var auto2 = new Auto();
        when(autoRepository.findAll()).thenReturn(List.of(auto1, auto2));

        // Act
        var result = autoService.getAll();

        // Assert
        assertThat(result).hasSize(2).contains(auto1, auto2);
    }


    @Test
    void can_get_auto_by_id() {
        // Arrange
        var auto = new Auto();
        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));

        // Act
        var result = autoService.getAuto(1L);

        // Assert
        assertThat(result).isPresent().contains(auto);
    }

    @Test
    void getAuto_should_return_empty_when_not_found() {
        // Arrange
        when(autoRepository.findById(any())).thenReturn(Optional.empty());

        // Act
        var result = autoService.getAuto(1L);

        // Assert
        assertThat(result).isNotPresent();
    }


    @Test
    void can_update_auto_farbe() {
        // Arrange
        var kennzeichen = new Kennzeichen("W123455");
        var garantie = LocalDate.of(1990, 1, 1);
        var farbe = "Rot";
        var vorbesitzer = 0;
        var modell = new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        var besitzer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        var auto = Auto.builder().kennzeichen(kennzeichen)
                .garantie(garantie)
                .farbe(farbe)
                .vorbesitzer(vorbesitzer)
                .modell(modell)
                .besitzer(besitzer).build();
        auto.setAutoId(new Auto.AutoId(1L));
        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));
        when(autoRepository.save(any(Auto.class))).thenReturn(auto);

        // Act
        var result = autoService.updateAutofarbe(1L, "Blau");

        // Assert
        assertThat(result.getFarbe()).isEqualTo("Blau");
    }

    @Test
    void updateAutofarbe_should_throw_ServiceException_when_not_found() {
        // Arrange
        when(autoRepository.findById(any())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ServiceException.class, () -> {
            autoService.updateAutofarbe(1L, "Blau");
        });
    }

    @Test
    void can_update_auto_vorbesitzer() {
        // Arrange
        var auto = new Auto();
        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));
        when(autoRepository.save(any(Auto.class))).thenReturn(auto);

        // Act
        var result = autoService.updateAutovorbesitzer(1L, 2);

        // Assert
        assertThat(result.getVorbesitzer()).isEqualTo(2);
    }

    @Test
    void updateAutovorbesitzer_should_throw_ServiceException_when_not_found() {
        // Arrange
        when(autoRepository.findById(any())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ServiceException.class, () -> {
            autoService.updateAutovorbesitzer(1L, 2);
        });
    }

    @Test
    void can_delete_auto() {
        // Arrange
        var auto = new Auto();
        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));
        doNothing().when(autoRepository).delete(any(Auto.class));

        // Act
        autoService.deleteAuto(1L);

        // Assert
        verify(autoRepository, times(1)).delete(auto);
    }

    @Test
    void deleteAuto_should_throw_RuntimeException_when_not_found() {
        // Arrange
        when(autoRepository.findById(any())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            autoService.deleteAuto(1L);
        });
    }
}