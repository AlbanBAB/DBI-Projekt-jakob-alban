package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterCreateCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateTelCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.dtos.MitarbeiterDto;
import com.example.ciuban_babatinca_pos.service.AutoService;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(controllers = MitarbeiterRestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class MitarbeiterRestControllerTest {

    private @Autowired MockMvc mockMvc;
    private @MockitoBean MitarbeiterService mitarbeiterService;
    private ObjectMapper objectMapper;
    @MockitoBean
    private SecurityConfig securityConfig;
    @MockitoBean
    private TokenService tokenService;
    @MockitoBean
    private ApiKeyService apiKeyService;

    @Test
    @WithMockUser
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
    @WithMockUser
    void get_mitarbeiter_by_id_returns_200_OK() throws Exception {
        var vorname = "Klaus";
        var nachname = "Unger";
        var geburtsdatum = LocalDate.of(1990, 1, 1);
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("klaus@gmail.com");
        var mitarbeiter = new Mitarbeiter(vorname, nachname, telefonnummer, email, MitarbeiterTyp.AUFSICHT);
        mitarbeiter.setId(new Person.PersonId(1L));

        when(mitarbeiterService.getMitarbeiter(1L)).thenReturn(java.util.Optional.of(mitarbeiter));

        mockMvc.perform(get("/mitarbeiters/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.vorname").value("Klaus"))
                .andExpect(jsonPath("$.nachname").value("Unger"))
                .andExpect(jsonPath("$.tel.value").value("+430123456789"))
                .andExpect(jsonPath("$.email.value").value("klaus@gmail.com"));
    }


    @Test
    @WithMockUser
    void get_all_mitarbeiter_with_no_data_returns_204_NOCONTENT() throws Exception {
        when(mitarbeiterService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/mitarbeiters"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void create_mitarbeiter_returns_201_Created() throws Exception {
        var mitarbeiter = new Mitarbeiter("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), MitarbeiterTyp.MANAGER);
        mitarbeiter.setId(new Person.PersonId(99L));
        var mitarbeiterDto = new MitarbeiterDto(mitarbeiter);

        when(mitarbeiterService.createMitarbeiter(anyString(), any(MitarbeiterCreateCommand.class))).thenReturn(mitarbeiter);

        mockMvc.perform(post("/mitarbeiters")
                        .with(csrf())
                        .header("apiKey", "validApiKey")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(mitarbeiterDto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.vorname").value("David"))
                .andExpect(jsonPath("$.nachname").value("Ciuban"))
                .andExpect(jsonPath("$.tel.value").value("+430123456789"));
    }


    @Test
    @WithMockUser
    void update_mitarbeiter_tel_returns_200_OK() throws Exception {
        var Id = 99L;
        var apiKey = "validApiKey";
        var mitarbeiter = new Mitarbeiter("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), MitarbeiterTyp.AUFSICHT);
        mitarbeiter.setId(new Person.PersonId(Id));

        String neueTel = "+430123456781";
        var command = new MitarbeiterUpdateTelCommand(Id, new Telefonnummer(neueTel));

        when(mitarbeiterService.updateMitarbeiterTel(eq(apiKey), any(MitarbeiterUpdateTelCommand.class)))
                .thenAnswer(invocation -> {
                    MitarbeiterUpdateTelCommand cmd = invocation.getArgument(1);
                    mitarbeiter.setTelefonnummer(new Telefonnummer(cmd.tel().value()));
                    return mitarbeiter;
                });

        mockMvc.perform(put("/mitarbeiters/" + apiKey + "/telefonnummer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(command)))
                        .andExpect(status().isOk())
                        .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser
    void update_mitarbeiter_email_returns_200_OK() throws Exception {
        var id = new Person.PersonId(99L);
        var apiKey = "validApiKey";
        var mitarbeiter = new Mitarbeiter("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), MitarbeiterTyp.AUFSICHT);
        mitarbeiter.setId(id);

        String neueEmail = "alban@gmail.at";
        var command = new MitarbeiterUpdateEmailCommand(99L,new Email(neueEmail));

        when(mitarbeiterService.updateMitarbeiterEmail(eq(apiKey), any(MitarbeiterUpdateEmailCommand.class)))
                .thenAnswer(invocation -> {
                    MitarbeiterUpdateEmailCommand cmd = invocation.getArgument(1);
                    mitarbeiter.setEmail(new Email(cmd.email().value()));
                    return mitarbeiter;
                });

        mitarbeiterService.updateMitarbeiterEmail(apiKey, command);

        mockMvc.perform(put("/mitarbeiters/" + apiKey + "/email")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.email.value").value(neueEmail));
    }


    @Test
    @WithMockUser
    void delete_person_returns_204_NoContent_when_successful() throws Exception {
        String apiKey = "validApiKey";
        Long Id = 1L;

        doNothing().when(mitarbeiterService).deleteMitarbeiter(apiKey, Id);

        mockMvc.perform(delete("/mitarbeiters/" + apiKey + "/" + Id)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(mitarbeiterService, times(1)).deleteMitarbeiter(apiKey, Id);
    }

    @Test
    @WithMockUser
    void delete_Mitarbeiter_returns_404_NotFound_when_auto_does_not_exist() throws Exception {
        String apiKey = "validApiKey";
        Long Id = 99L;

        doThrow(new EntityNotFoundException("Mitarbeiter mit ID " + Id + " nicht gefunden"))
                .when(mitarbeiterService).deleteMitarbeiter(apiKey, Id);

        mockMvc.perform(delete("/mitarbeiters/" + apiKey + "/" + Id)
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void delete_Mitarbeiter_returns_401_Unauthorized_when_apiKey_is_invalid() throws Exception {
        String invalidApiKey = "invalidApiKey";
        Long Id = 1L;

        doThrow(new SecurityException("Ungültiger API-Key!"))
                .when(mitarbeiterService).deleteMitarbeiter(invalidApiKey, Id);

        mockMvc.perform(delete("/mitarbeiters/" + invalidApiKey + "/" + Id)
                        .with(csrf()))
                .andExpect(status().isUnauthorized());
    }

}