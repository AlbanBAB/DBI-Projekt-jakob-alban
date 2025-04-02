package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoCreateCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateFarbeCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.dtos.AutoDto;
import com.example.ciuban_babatinca_pos.service.AutoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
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

import static com.fasterxml.jackson.databind.type.LogicalType.Collection;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AutoRestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class AutoRestControllerTest {

    private @Autowired MockMvc mockMvc;
    private @MockitoBean AutoService autoService;
    @Autowired
    private ObjectMapper objectMapper;




    @Test
    void get_all_autos_with_data_returns_200_0K() throws Exception {
        var kennzeichen = new Kennzeichen("W123455");
        var garantie = LocalDate.of(1990, 1, 1);
        var farbe = "Rot";
        var vorbesitzer = 1;
        var modell = new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        kaeufer.setId(new Person.PersonId(99L));
        var auto = Auto.builder().kennzeichen(kennzeichen).garantie(garantie).farbe(farbe).vorbesitzer(vorbesitzer).modell(modell).besitzer(kaeufer).build();

        when(autoService.getAll()).thenReturn(List.of(auto));
        mockMvc.perform(get("/autos"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].kennzeichen.value").value("W123455"))
                .andExpect(jsonPath("$[0].farbe").value("Rot"))
                .andExpect(jsonPath("$[0].vorbesitzer").value(1))
                .andExpect(jsonPath("$[0].modell.marke").value(modell.marke()))
                .andExpect(jsonPath("$[0].modell.marke").value(modell.marke()));

    }

    @Test
    void get_all_autos_with_no_data_returns_204_NOCONTENT() throws Exception {
        when(autoService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/autos"))
                .andExpect(status().isNoContent());
    }


    @Test
    void create_auto_returns_201_Created() throws Exception {
        var kennzeichen = new Kennzeichen("W123455");
        var garantie = LocalDate.of(1990, 1, 1);
        var farbe = "Rot";
        var vorbesitzer = 1;
        var modell = new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        kaeufer.setId(new Person.PersonId(99L));
        var auto = Auto.builder().kennzeichen(kennzeichen).garantie(LocalDate.of(1990, 1, 1)).farbe(farbe).vorbesitzer(vorbesitzer).modell(modell).besitzer(kaeufer).build();

        var autoDto = new AutoDto(auto);

        when(autoService.createAuto(anyString(), any(AutoCreateCommand.class))).thenReturn(auto);

        mockMvc.perform(post("/autos")
                        .header("apiKey", "validApiKey")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(autoDto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.kennzeichen.value").value(kennzeichen))
                .andExpect(jsonPath("$.farbe").value(farbe))
                .andExpect(jsonPath("$.vorbesitzer").value(vorbesitzer))
                .andExpect(jsonPath("$.modell.marke").value(modell.marke()))
                .andExpect(jsonPath("$.modell.marke").value(modell.marke()));
    }


    @Test
    void update_auto_farbe_returns_200_OK() throws Exception {
        var apiKey = "validApiKey";
        var autoId = 1L;
        var neueFarbe = "Blau";
        var kennzeichen = new Kennzeichen("W123455");
        var garantie = LocalDate.of(1990, 1, 1);
        var farbe = "Rot";
        var vorbesitzer = 1;
        var modell = new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        kaeufer.setId(new Person.PersonId(99L));
        var auto = Auto.builder().kennzeichen(kennzeichen).garantie(LocalDate.of(1990, 1, 1)).farbe(farbe).vorbesitzer(vorbesitzer).modell(modell).besitzer(kaeufer).build();
        auto.setAutoId(new Auto.AutoId(autoId));
        var command = new AutoUpdateFarbeCommand(autoId, neueFarbe);
        when(autoService.updateAutoFarbe(eq(apiKey), any(AutoUpdateFarbeCommand.class))).thenReturn(auto);

        mockMvc.perform(put("/"+apiKey+"/farbe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.farbe").value(neueFarbe));
    }



}