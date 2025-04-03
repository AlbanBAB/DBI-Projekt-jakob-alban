package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterCreateCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.dtos.MitarbeiterDto;
import com.example.ciuban_babatinca_pos.service.AutoService;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(controllers = MitarbeiterRestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class MitarbeiterRestControllerTest {

    private @Autowired MockMvc mockMvc;
    private @MockitoBean MitarbeiterService mitarbeiterService;
    private ObjectMapper objectMapper;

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


    @Test
    void get_all_mitarbeiter_with_no_data_returns_204_NOCONTENT() throws Exception {
        when(mitarbeiterService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/mitarbeiters"))
                .andExpect(status().isNoContent());
    }

    @Test
    void create_mitarbeiter_returns_201_Created() throws Exception {
        var mitarbeiter = new Mitarbeiter("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), MitarbeiterTyp.MANAGER);
        mitarbeiter.setId(new Person.PersonId(99L));
        var mitarbeiterDto = new MitarbeiterDto(mitarbeiter);

        when(mitarbeiterService.createMitarbeiter(anyString(), any(MitarbeiterCreateCommand.class))).thenReturn(mitarbeiter);

        mockMvc.perform(post("/mitarbeiters")
                        .header("apiKey", "validApiKey")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(mitarbeiterDto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.vorname").value("David"))
                .andExpect(jsonPath("$.nachname").value("Ciuban"))
                .andExpect(jsonPath("$.tel.value").value("+430123456789"));
    }




}