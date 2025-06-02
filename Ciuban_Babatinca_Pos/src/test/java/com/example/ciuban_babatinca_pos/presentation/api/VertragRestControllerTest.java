package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragCreateCommand;
import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragUpdateAutoCommand;
import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragUpdateKaeuferCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.dtos.VertragDto;
import com.example.ciuban_babatinca_pos.service.PersonService;
import com.example.ciuban_babatinca_pos.service.VertragService;
import com.example.ciuban_babatinca_pos.springsecurity.SecurityConfig;
import com.example.ciuban_babatinca_pos.springsecurity.TokenService;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(controllers = VertragRestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class VertragRestControllerTest {

    private @Autowired MockMvc mockMvc;
    private @MockitoBean VertragService vertragService;
    private ObjectMapper objectMapper;
    @MockitoBean
    private SecurityConfig securityConfig;
    @MockitoBean
    private TokenService tokenService;
    @MockitoBean
    private ApiKeyService apiKeyService;

    @Test
    @WithMockUser
    void get_vertrag_by_id_returns_200_OK() throws Exception {
        Modell modell = new Modell("VW", "POLO", 200, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        Kaeufer kaeufer1 = new Kaeufer("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@dsds.at"), new Adresse("Wien", "1000", "Waltenhofengasse", "5"));
        var auto = Auto.builder().kennzeichen(new Kennzeichen("W28392"))
                .garantie(LocalDate.of(1990, 1, 1))
                .farbe("Rot")
                .vorbesitzer(2)
                .modell(modell)
                .besitzer(kaeufer1).build();

        var kaeufer = auto.getBesitzer();
        var verkaeufer = new Mitarbeiter("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        var vertrag = Vertrag.builder()
                .id(new Vertrag.VertragId(1L))
                .auto(auto)
                .kaeufer(kaeufer)
                .verkaeufer(verkaeufer)
                .build();


        when(vertragService.getVertrag(1L)).thenReturn(java.util.Optional.of(vertrag));

        mockMvc.perform(get("/vertrags/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.auto.kennzeichen").value("W28392"))
                .andExpect(jsonPath("$.auto.farbe").value("Rot"))
                .andExpect(jsonPath("$.auto.vorbesitzer").value(2))
                .andExpect(jsonPath("$.auto.modell.marke").value(modell.marke()))
                .andExpect(jsonPath("$.auto.modell.marke").value(modell.marke()))
                .andExpect(jsonPath("$.kaeufer.vorname").value("alban"))
                .andExpect(jsonPath("$.kaeufer.nachname").value("babatinca"))
                .andExpect(jsonPath("$.kaeufer.tel").value("+430123456789"));


    }

    @Test
    @WithMockUser
    void get_all_vertraege_with_data_returns_200_0K() throws Exception {
        Modell modell = new Modell("VW", "POLO", 200, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        Kaeufer kaeufer1 = new Kaeufer("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@dsds.at"), new Adresse("Wien", "1000", "Waltenhofengasse", "5"));
        var auto = Auto.builder().kennzeichen(new Kennzeichen("W28392"))
                .garantie(LocalDate.of(1990, 1, 1))
                .farbe("Rot")
                .vorbesitzer(2)
                .modell(modell)
                .besitzer(kaeufer1).build();

        var kaeufer = auto.getBesitzer();
        var verkaeufer = new Mitarbeiter("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        var vertrag = Vertrag.builder()
                .auto(auto)
                .kaeufer(kaeufer)
                .verkaeufer(verkaeufer)
                .build();
        when(vertragService.getAll()).thenReturn(List.of(vertrag));
        mockMvc.perform(get("/vertrags"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].auto.kennzeichen").value("W28392"))
                .andExpect(jsonPath("$[0].auto.farbe").value("Rot"))
                .andExpect(jsonPath("$[0].auto.vorbesitzer").value(2))
                .andExpect(jsonPath("$[0].auto.modell.marke").value(modell.marke()))
                .andExpect(jsonPath("$[0].auto.modell.marke").value(modell.marke()))
                .andExpect(jsonPath("$[0].kaeufer.vorname").value("alban"))
                .andExpect(jsonPath("$[0].kaeufer.nachname").value("babatinca"))
                .andExpect(jsonPath("$[0].kaeufer.tel").value("+430123456789"));


    }

    @Test
    @WithMockUser
    void get_all_vertrag_with_no_data_returns_204_NOCONTENT() throws Exception {
        when(vertragService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/vertrags"))
                .andExpect(status().isNoContent());
    }


    @Test
    @WithMockUser
    void create_vertrag_returns_201_Created() throws Exception {
        Modell modell = new Modell("VW", "POLO", 200, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        Kaeufer kaeufer1 = new Kaeufer("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@dsds.at"), new Adresse("Wien", "1000", "Waltenhofengasse", "5"));
        var auto = Auto.builder().kennzeichen(new Kennzeichen("W28392"))
                .garantie(LocalDate.of(1990, 1, 1))
                .farbe("Rot")
                .vorbesitzer(2)
                .modell(modell)
                .besitzer(kaeufer1).build();

        var kaeufer = auto.getBesitzer();
        var verkaeufer = new Mitarbeiter("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        var vertrag = Vertrag.builder()
                .auto(auto)
                .kaeufer(kaeufer)
                .verkaeufer(verkaeufer)
                .build();
        var vertragDto = new VertragDto(vertrag);

        when(vertragService.createVertrag(anyString(), any(VertragCreateCommand.class))).thenReturn(vertrag);

        mockMvc.perform(post("/vertrags")
                        .with(csrf())
                        .header("apiKey", "validApiKey")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(vertragDto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.auto.kennzeichen").value("W28392"))
                .andExpect(jsonPath("$.auto.farbe").value("Rot"))
                .andExpect(jsonPath("$.auto.vorbesitzer").value(2))
                .andExpect(jsonPath("$.auto.modell.marke").value(modell.marke()))
                .andExpect(jsonPath("$.auto.modell.marke").value(modell.marke()))
                .andExpect(jsonPath("$.kaeufer.vorname").value("alban"))
                .andExpect(jsonPath("$.kaeufer.nachname").value("babatinca"))
                .andExpect(jsonPath("$.kaeufer.tel").value("+430123456789"));
    }

    @Test
    @WithMockUser
    void update_vertrag_auto_returns_200_OK() throws Exception {
        var apiKey = "validApiKey";
        var id = 1L;
        Modell modell = new Modell("VW", "POLO", 200, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        Kaeufer kaeufer1 = new Kaeufer("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@dsds.at"), new Adresse("Wien", "1000", "Waltenhofengasse", "5"));
        var auto = Auto.builder().kennzeichen(new Kennzeichen("W28392"))
                .garantie(LocalDate.of(1990, 1, 1))
                .farbe("Rot")
                .vorbesitzer(2)
                .modell(modell)
                .besitzer(kaeufer1).build();
        auto.setAutoId(new Auto.AutoId(id));

        var kaeufer = auto.getBesitzer();
        var verkaeufer = new Mitarbeiter("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        var vertrag = Vertrag.builder()
                .auto(auto)
                .kaeufer(kaeufer)
                .verkaeufer(verkaeufer)
                .build();
        vertrag.setId(new Vertrag.VertragId(id));
        var command = new VertragUpdateAutoCommand(id, 1L);



        when(vertragService.updateVertragAuto(eq(apiKey), any(VertragUpdateAutoCommand.class)))
                .thenAnswer(invocation -> {
                    VertragUpdateAutoCommand cmd = invocation.getArgument(1);
                    vertrag.setAuto(auto);
                    return vertrag;
                });
        vertragService.updateVertragAuto(apiKey, command);

        mockMvc.perform(put("/vertrags/" + apiKey + "/auto")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.auto.kennzeichen").value("W28392"));
    }

    @Test
    @WithMockUser
    void update_vertrag_kaeufer_returns_200_OK() throws Exception {
        var apiKey = "validApiKey";
        var id = 1L;
        Modell modell = new Modell("VW", "POLO", 200, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        Kaeufer kaeufer1 = new Kaeufer("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@dsds.at"), new Adresse("Wien", "1000", "Waltenhofengasse", "5"));
        var auto = Auto.builder().kennzeichen(new Kennzeichen("W28392"))
                .garantie(LocalDate.of(1990, 1, 1))
                .farbe("Rot")
                .vorbesitzer(2)
                .modell(modell)
                .besitzer(kaeufer1).build();
        auto.setAutoId(new Auto.AutoId(id));

        var kaeufer = auto.getBesitzer();
        var verkaeufer = new Mitarbeiter("alban", "babatinca", new Telefonnummer("+430123456789"), new Email("alban@spnegergasse.at"), MitarbeiterTyp.AUFSICHT);
        var vertrag = Vertrag.builder()
                .auto(auto)
                .kaeufer(kaeufer)
                .verkaeufer(verkaeufer)
                .build();
        vertrag.setId(new Vertrag.VertragId(id));
        var command = new VertragUpdateKaeuferCommand(id, 1L);



        when(vertragService.updateVertragKaeufer(eq(apiKey), any(VertragUpdateKaeuferCommand.class)))
                .thenAnswer(invocation -> {
                    VertragUpdateKaeuferCommand cmd = invocation.getArgument(1);
                    vertrag.setKaeufer(kaeufer);
                    return vertrag;
                });
        vertragService.updateVertragKaeufer(apiKey, command);

        mockMvc.perform(put("/vertrags/" + apiKey + "/kaeufer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.kaeufer.nachname").value("babatinca"));
    }

    @Test
    @WithMockUser
    void deleteVertrag_returns_204_NoContent_when_successful() throws Exception {
        String apiKey = "validApiKey";
        Long Id = 1L;

        doNothing().when(vertragService).deleteVertrag(apiKey, Id);

        mockMvc.perform(delete("/vertrags/"+apiKey+"/"+Id)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(vertragService, times(1)).deleteVertrag(apiKey, Id);
    }

}