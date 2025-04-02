package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import com.example.ciuban_babatinca_pos.service.PersonService;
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

@WebMvcTest(controllers = PersonRestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class PersonRestControllerTest {

    private @Autowired MockMvc mockMvc;
    private @MockitoBean PersonService personService;

    @Test
    void get_all_personen_with_data_returns_200_0K() throws Exception {
        var vorname = "Klaus";
       var nachname = "Unger";
      var  geburtsdatum = LocalDate.of(1990, 1, 1);
      var  telefonnummer = new Telefonnummer("+430123456789");
      var  email = new Email("klaus@gmail.com");
      var  person = new Person(vorname, nachname, geburtsdatum, telefonnummer, email);
        when(personService.getAll()).thenReturn(List.of(person));
        mockMvc.perform(get("/persons"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].vorname").value("Klaus"))
                .andExpect(jsonPath("$[0].nachname").value("Unger"))
                .andExpect(jsonPath("$[0].tel.value").value("+430123456789"));

    }

}