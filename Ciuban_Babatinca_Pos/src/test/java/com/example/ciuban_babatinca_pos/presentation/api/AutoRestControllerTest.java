package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoCreateCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateFarbeCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateVorbesitzerCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.dtos.AutoDto;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
import com.example.ciuban_babatinca_pos.service.AutoService;
import com.example.ciuban_babatinca_pos.springsecurity.SecurityConfig;
import com.example.ciuban_babatinca_pos.springsecurity.TokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.fasterxml.jackson.databind.type.LogicalType.Collection;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(AutoRestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class AutoRestControllerTest {

    private @Autowired MockMvc mockMvc;
    private @MockitoBean AutoService autoService;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private SecurityConfig securityConfig;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private ApiKeyService apiKeyService;


    @WithMockUser
    @Test
    void get_auto_by_id_returns_200_OK() throws Exception {
        var kennzeichen = new Kennzeichen("W123455");
        var garantie = LocalDate.of(1990, 1, 1);
        var farbe = "Rot";
        var vorbesitzer = 1;
        var modell = new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        kaeufer.setId(new Person.PersonId(99L));
        var auto = Auto.builder().kennzeichen(kennzeichen).garantie(garantie).farbe(farbe).vorbesitzer(vorbesitzer).modell(modell).besitzer(kaeufer).build();
        auto.setAutoId(new Auto.AutoId(1L));

        when(autoService.getAuto(1L)).thenReturn(java.util.Optional.of(auto));

        mockMvc.perform(get("/autos/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.kennzeichen").value(auto.getKennzeichen().value()))
                .andExpect(jsonPath("$.garantie").value(auto.getGarantie().toString()))
                .andExpect(jsonPath("$.farbe").value(auto.getFarbe()))
                .andExpect(jsonPath("$.vorbesitzer").value(auto.getVorbesitzer()))
                .andExpect(jsonPath("$.modell.marke").value(auto.getModell().marke()));
    }

    @WithMockUser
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
                .andExpect(jsonPath("$[0].kennzeichen").value(kennzeichen.value()))
                .andExpect(jsonPath("$[0].garantie").value(garantie.toString()))
                .andExpect(jsonPath("$[0].farbe").value("Rot"))
                .andExpect(jsonPath("$[0].vorbesitzer").value(1))
                .andExpect(jsonPath("$[0].modell.marke").value(modell.marke()));

    }

    @WithMockUser
    @Test
    void get_all_autos_with_no_data_returns_204_NOCONTENT() throws Exception {
        when(autoService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/autos"))
                .andExpect(status().isNoContent());
    }


    @Test
    @WithMockUser
    void create_auto_returns_201_Created() throws Exception {
        var kennzeichen = new Kennzeichen("W123455");
        var garantie = LocalDate.of(1990, 1, 1);
        var farbe = "Rot";
        var vorbesitzer = 1;
        var modell = new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        kaeufer.setId(new Person.PersonId(99L));
        var auto = Auto.builder().autoId(new Auto.AutoId(1L)).kennzeichen(kennzeichen).garantie(LocalDate.of(1990, 1, 1)).farbe(farbe).vorbesitzer(vorbesitzer).modell(modell).besitzer(kaeufer).build();
        var autoDto = new AutoDto(auto);

        when(autoService.createAuto(anyString(), any(AutoCreateCommand.class))).thenReturn(auto);

        mockMvc.perform(post("/autos")
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .header("apiKey", "validApiKey")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(autoDto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.kennzeichen").value(kennzeichen.value()))
                .andExpect(jsonPath("$.garantie").value(garantie.toString()))
                .andExpect(jsonPath("$.farbe").value(farbe))
                .andExpect(jsonPath("$.vorbesitzer").value(vorbesitzer))
                .andExpect(jsonPath("$.modell.marke").value(modell.marke()));
    }


    @Test
    @WithMockUser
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

        when(autoService.updateAutoFarbe(eq(apiKey), any(AutoUpdateFarbeCommand.class)))
                .thenAnswer(invocation -> {
                    AutoUpdateFarbeCommand cmd = invocation.getArgument(1);
                    auto.setFarbe(cmd.farbe());
                    return auto;
                });
        autoService.updateAutoFarbe(apiKey, command);

        mockMvc.perform(put("/autos/" + apiKey + "/farbe")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.farbe").value(neueFarbe));
    }

    @Test
    @WithMockUser
    void update_auto_vorbesitzer_returns_200_OK() throws Exception {
        var apiKey = "validApiKey";
        var autoId = 1L;
        var kennzeichen = new Kennzeichen("W123455");
        var garantie = LocalDate.of(1990, 1, 1);
        var farbe = "Rot";
        var vorbesitzer = 1;
        var neueVorbesitzer = 2;
        var modell = new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        kaeufer.setId(new Person.PersonId(99L));
        var auto = Auto.builder().kennzeichen(kennzeichen).garantie(LocalDate.of(1990, 1, 1)).farbe(farbe).vorbesitzer(vorbesitzer).modell(modell).besitzer(kaeufer).build();
        auto.setAutoId(new Auto.AutoId(autoId));
        var command = new AutoUpdateVorbesitzerCommand(autoId, neueVorbesitzer);

        when(autoService.updateAutoVorbesitzer(eq(apiKey), any(AutoUpdateVorbesitzerCommand.class)))
                .thenAnswer(invocation -> {
                    AutoUpdateVorbesitzerCommand cmd = invocation.getArgument(1);
                    auto.setVorbesitzer(cmd.vorbesitzer());
                    return auto;
                });
        autoService.updateAutoVorbesitzer(apiKey, command);

        mockMvc.perform(put("/autos/" + apiKey + "/vorbesitzer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.vorbesitzer").value(neueVorbesitzer));
    }

    @Test
    @WithMockUser
    void deleteAuto_returns_204_NoContent_when_successful() throws Exception {
        String apiKey = "validApiKey";
        Long autoId = 1L;

        doNothing().when(autoService).deleteAuto(apiKey, autoId);

        mockMvc.perform(delete("/autos/" + apiKey + "/" + autoId)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(autoService, times(1)).deleteAuto(apiKey, autoId);
    }

    @Test
    @WithMockUser
    void deleteAuto_returns_404_NotFound_when_auto_does_not_exist() throws Exception {
        String apiKey = "validApiKey";
        Long autoId = 99L;

        doThrow(new EntityNotFoundException("Auto mit ID " + autoId + " nicht gefunden"))
                .when(autoService).deleteAuto(apiKey, autoId);

        mockMvc.perform(delete("/autos/" + apiKey + "/" + autoId)
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void deleteAuto_returns_401_Unauthorized_when_apiKey_is_invalid() throws Exception {
        String invalidApiKey = "invalidApiKey";
        Long autoId = 1L;

        doThrow(new SecurityException("Ungültiger API-Key!"))
                .when(autoService).deleteAuto(invalidApiKey, autoId);

        mockMvc.perform(delete("/autos/" + invalidApiKey + "/" + autoId)
                        .with(csrf()))
                .andExpect(status().isUnauthorized());
    }


}