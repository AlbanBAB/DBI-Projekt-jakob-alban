package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.service.PersonService;
import com.example.ciuban_babatinca_pos.service.VertragService;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(controllers = VertragRestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class VertragRestControllerTest {

    private @Autowired MockMvc mockMvc;
    private @MockitoBean VertragService vertragService;


    @Test
    void get_all_vertraege_with_data_returns_200_0K() throws Exception {
        Modell modell = new Modell("VW","POLO",200,5, Karosserie.SUV,Getriebe.AUTOMATIK);
        Kaeufer kaeufer1 = new Kaeufer("alban","babatinca",new Telefonnummer("+430123456789"),new Email("alban@dsds.at"),new Adresse("Wien","1000","Waltenhofengasse","5"));
        var auto = Auto.builder().kennzeichen(new Kennzeichen("W28392"))
                .garantie(LocalDate.of(1990, 1, 1))
                .farbe("Rot")
                .vorbesitzer(2)
                .modell(modell)
                .besitzer(kaeufer1).build();

      var  kaeufer= auto.getBesitzer();
      var  verkaeufer = new Mitarbeiter("alban","babatinca",new Telefonnummer("+430123456789"),new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
      var  vertrag = Vertrag.builder()
                .auto(auto)
                .kaeufer(kaeufer)
                .verkaeufer(verkaeufer)
                .build();
        when(vertragService.getAll()).thenReturn(List.of(vertrag));
        mockMvc.perform(get("/vertrags"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].auto.kennzeichen.value").value("W28392"))
                .andExpect(jsonPath("$[0].auto.farbe").value("Rot"))
                .andExpect(jsonPath("$[0].auto.vorbesitzer").value(2))
                .andExpect(jsonPath("$[0].auto.modell.marke").value(modell.marke()))
                .andExpect(jsonPath("$[0].auto.modell.marke").value(modell.marke()))
                .andExpect(jsonPath("$[0].kaeufer.vorname").value("alban"))
                .andExpect(jsonPath("$[0].kaeufer.nachname").value("babatinca"))
                .andExpect(jsonPath("$[0].kaeufer.tel.value").value("+430123456789"));


    }

}