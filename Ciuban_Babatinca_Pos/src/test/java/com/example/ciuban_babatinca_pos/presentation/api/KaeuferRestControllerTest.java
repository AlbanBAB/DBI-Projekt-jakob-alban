package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoCreateCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateFarbeCommand;
import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferCreateCommand;
import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferUpdateAdresseCommand;
import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferUpdateTelCommand;
import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.dtos.AutoDto;
import com.example.ciuban_babatinca_pos.dtos.KaeuferDto;
import com.example.ciuban_babatinca_pos.service.AutoService;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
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
import java.util.LinkedHashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(controllers = KaeuferRestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class KaeuferRestControllerTest {

    private @Autowired MockMvc mockMvc;
    private @MockitoBean KaeuferService kaeuferService;
    @MockitoBean
    private SecurityConfig securityConfig;
    @MockitoBean
    private TokenService tokenService;
    @MockitoBean
    private ApiKeyService apiKeyService;

    @Test
    @WithMockUser
    void get_kaeufer_by_id_returns_200_OK() throws Exception {
        var vorname = "Alban";
        var nachname = "Babatinca";
        var kaeufer = new Kaeufer();
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("alban@gmail.com");
        var  adresse = new Adresse("Wien","1000","Waltenhofengasse","5");
        kaeufer = new Kaeufer(vorname, nachname,telefonnummer,email,adresse);
        kaeufer.setId(new Person.PersonId(1L));

        when(kaeuferService.getKaeufer(1L)).thenReturn(java.util.Optional.of(kaeufer));

        mockMvc.perform(get("/kaeufer/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.vorname").value("Alban"))
                .andExpect(jsonPath("$.nachname").value("Babatinca"))
                .andExpect(jsonPath("$.tel").value("+430123456789"))
                .andExpect(jsonPath("$.email").value("alban@gmail.com"))
                .andExpect(jsonPath("$.adresse.plz").value("1000"))
                .andExpect(jsonPath("$.adresse.strasse").value("Waltenhofengasse"))
                .andExpect(jsonPath("$.adresse.hausnr").value("5"));
    }

    @Test
    @WithMockUser
    void get_all_kaeufer_with_data_returns_200_0K() throws Exception {
        var vorname = "Alban";
        var nachname = "Babatinca";
        var kaeufer = new Kaeufer();
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("alban@gmail.com");
        var  adresse = new Adresse("Wien","1000","Waltenhofengasse","5");
        kaeufer = new Kaeufer(vorname, nachname,telefonnummer,email,adresse);
        when(kaeuferService.getAll()).thenReturn(List.of(kaeufer));
        mockMvc.perform(get("/kaeufer"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].vorname").value("Alban"))
                .andExpect(jsonPath("$[0].nachname").value("Babatinca"))
                .andExpect(jsonPath("$[0].tel").value("+430123456789"))
                .andExpect(jsonPath("$[0].email").value("alban@gmail.com"))
                .andExpect(jsonPath("$[0].adresse.plz").value("1000"))
                .andExpect(jsonPath("$[0].adresse.strasse").value("Waltenhofengasse"))
                .andExpect(jsonPath("$[0].adresse.hausnr").value("5"));

    }

    @Test
    @WithMockUser
    void get_all_kaeufer_with_no_data_returns_204_NOCONTENT() throws Exception {
        when(kaeuferService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/kaeufer"))
                .andExpect(status().isNoContent());
    }


    @Test
    @WithMockUser
    void create_auto_returns_201_Created() throws Exception {
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        kaeufer.setId(new Person.PersonId(99L));
        var kaeuferDto = new KaeuferDto(kaeufer);

        when(kaeuferService.createKaeufer(anyString(), any(KaeuferCreateCommand.class))).thenReturn(kaeufer);

        mockMvc.perform(post("/kaeufer")
                        .with(csrf())
                        .header("apiKey", "validApiKey")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(kaeuferDto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.vorname").value(kaeufer.getVorname()))
                .andExpect(jsonPath("$.nachname").value(kaeufer.getNachname()))
                .andExpect(jsonPath("$.tel").value(kaeufer.getTelefonnummer().value()))
                .andExpect(jsonPath("$.email").value(kaeufer.getEmail().value()))
                .andExpect(jsonPath("$.adresse.plz").value("1100"));
    }

    @Test
    @WithMockUser
    void update_kaeufer_tel_returns_200_OK() throws Exception {
        var id = new Person.PersonId(99L);
        var apiKey = "validApiKey";
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        kaeufer.setId(id);

        String neueTel = "+430123456781";
        var command = new KaeuferUpdateTelCommand(99L, neueTel);

        when(kaeuferService.updateKaeuferTel(eq(apiKey), any(KaeuferUpdateTelCommand.class)))
                .thenAnswer(invocation -> {
                    KaeuferUpdateTelCommand cmd = invocation.getArgument(1);
                    kaeufer.setTelefonnummer(new Telefonnummer(cmd.tel()));
                    return kaeufer;
                });

        kaeuferService.updateKaeuferTel(apiKey, command);

        mockMvc.perform(put("/kaeufer/" + apiKey + "/telefonnummer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.tel").value(neueTel));
    }

    @Test
    @WithMockUser
    void update_kaeufer_email_returns_200_OK() throws Exception {
        var id = new Person.PersonId(99L);
        var apiKey = "validApiKey";
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        kaeufer.setId(id);

        String neueEmail = "david@gmail.at";
        var command = new KaeuferUpdateEmailCommand(99L, neueEmail);

        when(kaeuferService.updateKaeuferEmail(eq(apiKey), any(KaeuferUpdateEmailCommand.class)))
                .thenAnswer(invocation -> {
                    KaeuferUpdateEmailCommand cmd = invocation.getArgument(1);
                    kaeufer.setEmail(new Email(cmd.email()));
                    return kaeufer;
                });

        kaeuferService.updateKaeuferEmail(apiKey, command);

        mockMvc.perform(put("/kaeufer/" + apiKey + "/email")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.email").value(neueEmail));
    }

    @Test
    @WithMockUser
    void update_kaeufer_adresse_returns_200_OK() throws Exception {
        var id = new Person.PersonId(99L);
        var apiKey = "validApiKey";
        var kaeufer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
        kaeufer.setId(id);

        Adresse neueAdresse = new Adresse("Wien", "1100", "spengergasse", "1");
        var command = new KaeuferUpdateAdresseCommand(99L, neueAdresse);

        when(kaeuferService.updateKaeuferAdresse(eq(apiKey), any(KaeuferUpdateAdresseCommand.class)))
                .thenAnswer(invocation -> {
                    KaeuferUpdateAdresseCommand cmd = invocation.getArgument(1);
                    kaeufer.setAdresse(cmd.adresse());
                    return kaeufer;
                });

        kaeuferService.updateKaeuferAdresse(apiKey, command);

        mockMvc.perform(put("/kaeufer/" + apiKey + "/adresse")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.adresse.hausnr").value(neueAdresse.hausnr()));
    }

    @Test
    @WithMockUser
    void deleteKaeufer_returns_204_NoContent_when_successful() throws Exception {
        String apiKey = "validApiKey";
        Long kaeuferId = 1L;

        doNothing().when(kaeuferService).deleteKaeufer(apiKey, kaeuferId);

        mockMvc.perform(delete("/kaeufer/" + apiKey + "/" + kaeuferId)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(kaeuferService, times(1)).deleteKaeufer(apiKey, kaeuferId);
    }

    @Test
    @WithMockUser
    void deleteKaeufer_returns_404_NotFound_when_auto_does_not_exist() throws Exception {
        String apiKey = "validApiKey";
        Long kaeuferId = 99L;

        doThrow(new EntityNotFoundException("Kaeufer mit ID " + kaeuferId + " nicht gefunden"))
                .when(kaeuferService).deleteKaeufer(apiKey, kaeuferId);

        mockMvc.perform(delete("/kaeufer/" + apiKey + "/" + kaeuferId)
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void deleteKaeufer_returns_401_Unauthorized_when_apiKey_is_invalid() throws Exception {
        String invalidApiKey = "invalidApiKey";
        Long kaeuferId = 1L;

        doThrow(new SecurityException("Ungültiger API-Key!"))
                .when(kaeuferService).deleteKaeufer(invalidApiKey, kaeuferId);

        mockMvc.perform(delete("/kaeufer/" + invalidApiKey + "/" + kaeuferId)
                        .with(csrf()))
                .andExpect(status().isUnauthorized());
    }

}