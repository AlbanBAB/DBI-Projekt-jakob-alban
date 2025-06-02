package com.example.ciuban_babatinca_pos.presentation.api;
import com.example.ciuban_babatinca_pos.commands.PersonCommands.PersonCreateCommand;
import com.example.ciuban_babatinca_pos.commands.PersonCommands.PersonUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.PersonCommands.PersonUpdateTelCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.dtos.PersonDto;
import com.example.ciuban_babatinca_pos.service.PersonService;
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


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(controllers = PersonRestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class PersonRestControllerTest {

    private @Autowired MockMvc mockMvc;
    private @MockitoBean PersonService personService;
    private ObjectMapper objectMapper;
    @MockitoBean
    private SecurityConfig securityConfig;
    @MockitoBean
    private TokenService tokenService;
    @MockitoBean
    private ApiKeyService apiKeyService;

    @Test
    @WithMockUser
    void get_all_personen_with_data_returns_200_0K() throws Exception {
        var vorname = "Klaus";
        var nachname = "Unger";
        var geburtsdatum = LocalDate.of(1990, 1, 1);
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("klaus@gmail.com");
        var person = new Person(vorname, nachname, geburtsdatum, telefonnummer, email);
        when(personService.getAll()).thenReturn(List.of(person));
        mockMvc.perform(get("/persons"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].vorname").value("Klaus"))
                .andExpect(jsonPath("$[0].nachname").value("Unger"))
                .andExpect(jsonPath("$[0].tel.value").value("+430123456789"));

    }

    @Test
    @WithMockUser
    void get_person_by_id_returns_200_OK() throws Exception {
        var vorname = "Klaus";
        var nachname = "Unger";
        var geburtsdatum = LocalDate.of(1990, 1, 1);
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("klaus@gmail.com");
        var person = new Person(vorname, nachname, geburtsdatum, telefonnummer, email);
        person.setId(new Person.PersonId(1L));

        when(personService.getPerson(1L)).thenReturn(java.util.Optional.of(person));

        mockMvc.perform(get("/persons/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.vorname").value("Klaus"))
                .andExpect(jsonPath("$.nachname").value("Unger"))
                .andExpect(jsonPath("$.tel.value").value("+430123456789"))
                .andExpect(jsonPath("$.email.value").value("klaus@gmail.com"));
    }



    @Test
    @WithMockUser
    void get_all_personen_with_no_data_returns_204_NOCONTENT() throws Exception {
        when(personService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/persons"))
                .andExpect(status().isNoContent());
    }


    @Test
    @WithMockUser
    void create_person_returns_201_Created() throws Exception {
        var vorname = "Klaus";
        var nachname = "Unger";
        var geburtsdatum = LocalDate.of(1990, 1, 1);
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("klaus@gmail.com");
        var person = new Person(vorname, nachname, geburtsdatum, telefonnummer, email);
        when(personService.createPerson(anyString(), any(PersonCreateCommand.class))).thenReturn(person);
        var personDto = new PersonDto(person);
        mockMvc.perform(post("/persons")
                        .with(csrf())
                        .header("apiKey", "validApiKey")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(personDto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser
    void delete_person_returns_204_NoContent_when_successful() throws Exception {
        String apiKey = "validApiKey";
        Long Id = 1L;

        doNothing().when(personService).deletePerson(apiKey, Id);

        mockMvc.perform(delete("/persons/" + apiKey + "/" + Id)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(personService, times(1)).deletePerson(apiKey, Id);
    }


    @Test
    @WithMockUser
    void update_person_email_returns_200_OK() throws Exception {
        var apiKey = "validApiKey";
        var Id = 1L;
        var neueEmail = new Email("alban@babatinca.at");
        var vorname = "Klaus";
        var nachname = "Unger";
        var geburtsdatum = LocalDate.of(1990, 1, 1);
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("klaus@gmail.com");
        var person = new Person(vorname, nachname, geburtsdatum, telefonnummer, email);
        person.setId(new Person.PersonId(Id));
        var command = new PersonUpdateEmailCommand(Id, neueEmail);
        when(personService.updatePersonEmail(eq(apiKey), any(PersonUpdateEmailCommand.class)))
                .thenAnswer(invocation -> {
                    PersonUpdateEmailCommand cmd = invocation.getArgument(1);
                    person.setEmail(cmd.email());
                    return person;
                });

        personService.updatePersonEmail(apiKey, command);

        mockMvc.perform(put("/persons/" + apiKey + "/email")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(command)))
                .andExpect(status().isOk());
    }


    @Test
    @WithMockUser
    void update_person_telefonnummer_returns_200_OK() throws Exception {
        var apiKey = "validApiKey";
        var Id = 1L;
        var neueTel = new Telefonnummer("+430987654321");
        var vorname = "Klaus";
        var nachname = "Unger";
        var geburtsdatum = LocalDate.of(1990, 1, 1);
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("klaus@gmail.com");
        var person = new Person(vorname, nachname, geburtsdatum, telefonnummer, email);
        person.setId(new Person.PersonId(Id));
        var command = new PersonUpdateTelCommand(Id, neueTel);
        when(personService.updatePersonTel(eq(apiKey), any(PersonUpdateTelCommand.class)))
                .thenAnswer(invocation -> {
                    PersonUpdateTelCommand cmd = invocation.getArgument(1);
                    person.setTelefonnummer(cmd.tel());
                    return person;
                });

        personService.updatePersonTel(apiKey, command);

        mockMvc.perform(put("/persons/" + apiKey + "/telefonnummer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(command)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void delete_Person_returns_404_NotFound_when_auto_does_not_exist() throws Exception {
        String apiKey = "validApiKey";
        Long Id = 99L;

        doThrow(new EntityNotFoundException("Person mit ID " + Id + " nicht gefunden"))
                .when(personService).deletePerson(apiKey, Id);

        mockMvc.perform(delete("/persons/" + apiKey + "/" + Id)
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void delete_Person_returns_401_Unauthorized_when_apiKey_is_invalid() throws Exception {
        String invalidApiKey = "invalidApiKey";
        Long Id = 1L;

        doThrow(new SecurityException("Ungültiger API-Key!"))
                .when(personService).deletePerson(invalidApiKey, Id);

        mockMvc.perform(delete("/persons/" + invalidApiKey + "/" + Id)
                        .with(csrf()))
                .andExpect(status().isUnauthorized());
    }

}