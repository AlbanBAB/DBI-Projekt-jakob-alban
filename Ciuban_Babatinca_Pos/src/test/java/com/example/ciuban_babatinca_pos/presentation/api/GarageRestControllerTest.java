package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateFarbeCommand;
import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageCreateCommand;
import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageUpdateAufsichtCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.dtos.GarageDto;
import com.example.ciuban_babatinca_pos.persistence.MitarbeiterRepository;
import com.example.ciuban_babatinca_pos.service.GarageService;
import com.example.ciuban_babatinca_pos.springsecurity.SecurityConfig;
import com.example.ciuban_babatinca_pos.springsecurity.TokenService;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(controllers = GarageRestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class GarageRestControllerTest {

    private @Autowired MockMvc mockMvc;
    private @MockitoBean GarageService garageService;
    @MockitoBean
    private SecurityConfig securityConfig;
    @MockitoBean
    private TokenService tokenService;
    @MockitoBean
    private ApiKeyService apiKeyService;

    @Test
    @WithMockUser
    void get_garage_by_id_returns_200_OK() throws Exception {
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
        garage.setId(new Garage.GarageID(1L));

        when(garageService.getGarage(1L)).thenReturn(java.util.Optional.of(garage));
        mockMvc.perform(get("/garages/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bezeichnung").value("Bezeichnung"))
                .andExpect(jsonPath("$.plaetze").value(1))
                .andExpect(jsonPath("$.adresse.plz").value("1000"))
                .andExpect(jsonPath("$.adresse.strasse").value("Waltenhofengasse"))
                .andExpect(jsonPath("$.aufsicht.vorname").value("alban"));
    }

    @Test
    @WithMockUser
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

    @Test
    @WithMockUser
    void get_all_garagen_with_no_data_returns_204_NoContent() throws Exception {
        when(garageService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/garages"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void create_garage_returns_201_Created() throws Exception {
        var bezeichnung = "Neue Garage";
        var plaetze = 10;
        var adresse = new Adresse("Wien", "1010", "Neugasse", "10");
        var aufsicht = new Mitarbeiter("Max", "Mustermann", new Telefonnummer("+430987654321"), new Email("max@mustermann.at"), MitarbeiterTyp.AUFSICHT);
        aufsicht.setId(new Person.PersonId(100L));
        var garage = Garage.builder()
                .bezeichnung(bezeichnung)
                .plaetze(plaetze)
                .adresse(adresse)
                .aufsicht(aufsicht)
                .build();
        var garageDto = new GarageDto(garage);

        when(garageService.createGarage(eq("validApiKey"), any(GarageCreateCommand.class)))
                .thenReturn(garage);

        mockMvc.perform(post("/garages")
                        .with(csrf())
                        .header("apiKey", "validApiKey")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(garageDto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bezeichnung").value("Neue Garage"))
                .andExpect(jsonPath("$.plaetze").value(10))
                .andExpect(jsonPath("$.adresse.plz").value("1010"))
                .andExpect(jsonPath("$.adresse.strasse").value("Neugasse"))
                .andExpect(jsonPath("$.aufsicht.vorname").value("Max"));
    }

    @Test
    @WithMockUser
    void update_garage_aufsicht_returns_200_OK() throws Exception {
        var apiKey = "validApiKey";
        var garageId = 1L;
        var neueAufsicht = new Mitarbeiter("Max", "Mustermann", new Telefonnummer("+430123456789"), new Email("max.mustermann@beispiel.at"), MitarbeiterTyp.AUFSICHT);
        neueAufsicht.setId(new Person.PersonId(101L));

        var bezeichnung = "Bezeichnung";
        var plaetze = 1;
        var adresse = new Adresse("Wien", "1000", "Waltenhofengasse", "5");
        var alteAufsicht = new Mitarbeiter("Alban", "Babatinca", new Telefonnummer("+430123456789"), new Email("alban@spengergasse.at"), MitarbeiterTyp.AUFSICHT);
        alteAufsicht.setId(new Person.PersonId(99L));

        var garage = Garage.builder()
                .id(new Garage.GarageID(garageId))
                .bezeichnung(bezeichnung)
                .plaetze(plaetze)
                .adresse(adresse)
                .aufsicht(alteAufsicht)
                .build();

        var command = new GarageUpdateAufsichtCommand(garageId, neueAufsicht.getId().id());

        when(garageService.updateGaragemitarbeiter(eq(apiKey), any(GarageUpdateAufsichtCommand.class)))
                .thenAnswer(invocation -> {
                    GarageUpdateAufsichtCommand cmd = invocation.getArgument(1);
                    garage.setAufsicht(neueAufsicht);
                    return garage;
                });
        garageService.updateGaragemitarbeiter(apiKey, command);

        mockMvc.perform(put("/garages/" + apiKey + "/mitarbeiter")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bezeichnung").value(bezeichnung))
                .andExpect(jsonPath("$.aufsicht.vorname").value("Max"))
                .andExpect(jsonPath("$.aufsicht.nachname").value("Mustermann"));
    }

    @Test
    @WithMockUser
    void deleteGarage_returns_204_NoContent_when_successful() throws Exception {
        String apiKey = "validApiKey";
        Long garageId = 1L;

        doNothing().when(garageService).deleteGarage(apiKey, garageId);

        mockMvc.perform(delete("/garages/" + apiKey + "/" + garageId)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(garageService, times(1)).deleteGarage(apiKey, garageId);
    }

    @Test
    @WithMockUser
    void deleteGarage_returns_404_NotFound_when_auto_does_not_exist() throws Exception {
        String apiKey = "validApiKey";
        Long garageId = 98L;

        doThrow(new EntityNotFoundException("Garage mit ID " + garageId + " nicht gefunden"))
                .when(garageService).deleteGarage(apiKey, garageId);

        mockMvc.perform(delete("/garages/" + apiKey + "/" + garageId)
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void deleteGarage_returns_401_Unauthorized_when_apiKey_is_invalid() throws Exception {
        String invalidApiKey = "invalidApiKey";
        Long garageId = 1L;

        doThrow(new SecurityException("Ungültiger API-Key!"))
                .when(garageService).deleteGarage(invalidApiKey, garageId);

        mockMvc.perform(delete("/garages/" + invalidApiKey + "/" + garageId)
                        .with(csrf()))
                .andExpect(status().isUnauthorized());
    }

}