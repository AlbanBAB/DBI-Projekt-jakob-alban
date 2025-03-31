package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.persistence.AutoRepository;
import com.example.ciuban_babatinca_pos.persistence.KaeuferRepository;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
import com.example.ciuban_babatinca_pos.persistence.VertragRepository;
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
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class VertragServiceTest {

    private @Mock VertragRepository vertragRepository;
    private @Mock AutoRepository autoRepository;
    private @Mock KaeuferRepository kaeuferRepository;
    private @Mock MitarbeiterRepository mitarbeiterRepository;
    private VertragService vertragService;

    @BeforeEach
    void setUp() {
        assumeThat(autoRepository).isNotNull();
        assumeThat(kaeuferRepository).isNotNull();
        assumeThat(mitarbeiterRepository).isNotNull();
        vertragService = new VertragService(vertragRepository,mitarbeiterRepository,kaeuferRepository,autoRepository);
    }

    @Test
    void can_create_vertrag_with_existing_entitys(){
        var kennzeichen = new Kennzeichen("W123455");
        var garantie = LocalDate.of(1990, 1, 1);
        var farbe = "Rot";
        var vorbesitzer = 1;
        var modell = new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK); // todo - TestFixtures
        var kaeufer1 = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        var kaeufer2 = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        var mitarbeiter = new Mitarbeiter("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), MitarbeiterTyp.AUFSICHT);
        var auto = Auto.builder().kennzeichen(kennzeichen)
                .garantie(garantie)
                .farbe(farbe)
                .vorbesitzer(vorbesitzer)
                .modell(modell)
                .besitzer(kaeufer1).build();

        auto.setAutoId(new Auto.AutoId(10L));
        mitarbeiter.setId(new Person.PersonId(20L));
        kaeufer2.setId(new Person.PersonId(30L));

        var vertrag  = Vertrag.builder()
                .auto(auto)
                .kaeufer(kaeufer2)
                .verkaeufer(mitarbeiter)
                .build();

        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer2));
        when(vertragRepository.save(any(Vertrag.class))).thenReturn(vertrag);

        var result = vertragService.createVertrag(auto.getAutoId().id(),kaeufer2.getId().id(),mitarbeiter.getId().id());

        assertThat(result).isNotNull();


    }


    @Test
    void createVertrag_should_throw_ServiceException_when_save_fails() {
        var kennzeichen = new Kennzeichen("W123455");
        var farbe = "Rot";
        var vorbesitzer = 1;
        var modell = new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        var mitarbeiter = new Mitarbeiter("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), MitarbeiterTyp.AUFSICHT);
        var auto = Auto.builder().kennzeichen(kennzeichen)
                .farbe(farbe)
                .vorbesitzer(vorbesitzer)
                .modell(modell)
                .besitzer(kaeufer).build();

        auto.setAutoId(new Auto.AutoId(10L));
        mitarbeiter.setId(new Person.PersonId(20L));
        kaeufer.setId(new Person.PersonId(30L));

        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));
        when(mitarbeiterRepository.findById(any())).thenReturn(Optional.of(mitarbeiter));
        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(kaeufer));
        when(vertragRepository.save(any(Vertrag.class))).thenThrow(new RuntimeException("Fehler beim Speichern"));

        assertThrows(ServiceException.class, () -> {
            vertragService.createVertrag(auto.getAutoId().id(), kaeufer.getId().id(), mitarbeiter.getId().id());
        });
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
    void getVertrag_should_return_empty_when_not_found() {
        when(vertragRepository.findById(any())).thenReturn(Optional.empty());

        var result = vertragService.getVertrag(1L);

        assertThat(result).isNotPresent();
    }

    @Test
    void can_update_vertrag_kaeufer() {
        var vertrag = new Vertrag();
        var neuerKaeufer = new Kaeufer("Neuer", "Kaeufer", new Telefonnummer("+430987654321"), new Email("neuer@gmail.com"), new Adresse("Wien", "1200", "neuegasse", "10"));
        neuerKaeufer.setId(new Person.PersonId(30L));

        when(kaeuferRepository.findById(any())).thenReturn(Optional.of(neuerKaeufer));
        when(vertragRepository.findById(any())).thenReturn(Optional.of(vertrag));
        when(vertragRepository.save(any(Vertrag.class))).thenReturn(vertrag);

        var result = vertragService.updateVertragkauefer(1L, neuerKaeufer.getId().id());

        assertThat(result).isNotNull();
        assertThat(result.getKaeufer()).isEqualTo(neuerKaeufer);
    }
    @Test
    void updateVertragkauefer_should_throw_ServiceException_when_not_found() {
        when(vertragRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> {
            vertragService.updateVertragkauefer(1L, null);
        });
    }


    @Test
    void can_update_vertrag_auto() {
        var vertrag = new Vertrag();
        var kennzeichen = new Kennzeichen("W123455");
        var farbe = "Rot";
        var vorbesitzer = 1;
        var modell = new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        var mitarbeiter = new Mitarbeiter("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), MitarbeiterTyp.AUFSICHT);
        var auto = Auto.builder().kennzeichen(kennzeichen)
                .farbe(farbe)
                .vorbesitzer(vorbesitzer)
                .modell(modell)
                .besitzer(kaeufer).build();
        auto.setAutoId(new Auto.AutoId(30L));

        when(autoRepository.findById(any())).thenReturn(Optional.of(auto));
        when(vertragRepository.findById(any())).thenReturn(Optional.of(vertrag));
        when(vertragRepository.save(any(Vertrag.class))).thenReturn(vertrag);

        var result = vertragService.updateVertragAuto(1L, auto.getAutoId().id());

        assertThat(result).isNotNull();
        assertThat(result.getAuto()).isEqualTo(auto);
    }

    @Test
    void updateVertraAuto_should_throw_ServiceException_when_not_found() {
        when(vertragRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> {
            vertragService.updateVertragAuto(1L, null);
        });
    }

    @Test
    void can_delete_vertrag() {
        var vertrag = new Vertrag();
        when(vertragRepository.findById(any())).thenReturn(Optional.of(vertrag));
        doNothing().when(vertragRepository).delete(any(Vertrag.class));

        vertragService.deleteVertrag(1L);

        verify(vertragRepository, times(1)).delete(vertrag);
    }

    @Test
    void deleteVertrag_should_throw_ServiceException_when_not_found() {
        when(vertragRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> {
            vertragService.deleteVertrag(1L);
        });
    }


}