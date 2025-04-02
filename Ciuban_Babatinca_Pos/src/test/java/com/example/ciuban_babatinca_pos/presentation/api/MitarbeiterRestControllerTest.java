package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.service.AutoService;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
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

@WebMvcTest(controllers = MitarbeiterRestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class MitarbeiterRestControllerTest {

    private @Autowired MockMvc mockMvc;
    private @MockitoBean MitarbeiterService mitarbeiterService;

    @Test
    void get_all_mitarbeiter_with_data_returns_200_0K() throws Exception {
        var vorname = "Alban";
        var nachname = "Babatinca";
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("alban@gmail.com");
        var mitarbeiterTyp = MitarbeiterTyp.MANAGER;
        var mitarbeiter = new Mitarbeiter(vorname, nachname, telefonnummer, email, mitarbeiterTyp);
        when(mitarbeiterService.getAll()).thenReturn(List.of(mitarbeiter));
        mockMvc.perform(get("/mitarbeiters"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].vorname").value("Alban"))
                .andExpect(jsonPath("$[0].nachname").value("Babatinca"))
                .andExpect(jsonPath("$[0].tel.value").value("+430123456789"))
                .andExpect(jsonPath("$[0].typ").value("MANAGER"));

    }

}