package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.service.GarageService;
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

@WebMvcTest(controllers = GarageRestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class GarageRestControllerTest {

    private @Autowired MockMvc mockMvc;
    private @MockitoBean GarageService garageService;

    @Test
    void get_all_garagen_with_data_returns_200_0K() throws Exception {
        var bezeichnung = "Bezeichnung";
        var plaetze = 1;
        var adresse = new Adresse("Wien", "1000", "Waltenhofengasse", "5");
        var aufsicht = new Mitarbeiter("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        aufsicht.setId(new Person.PersonId(99L));
        var garage = Garage.builder()
                .bezeichnung(bezeichnung)
                .plaetze(plaetze)
                .adresse(adresse)
                .aufsicht(aufsicht)
                .build();
        when(garageService.getAll()).thenReturn(List.of(garage));
        mockMvc.perform(get("/garages"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].bezeichnung").value("Bezeichnung"))
                .andExpect(jsonPath("$[0].plaetze").value(1))
                .andExpect(jsonPath("$[0].adresse.plz").value("1000"))
                .andExpect(jsonPath("$[0].adresse.strasse").value("Waltenhofengasse"))
                .andExpect(jsonPath("$[0].aufsicht.vorname").value("alban"));

    }

}