package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.service.AutoService;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
import com.example.ciuban_babatinca_pos.springsecurity.SecurityConfig;
import com.example.ciuban_babatinca_pos.springsecurity.TokenService;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(controllers = AutoController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class AutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AutoService autoService;

    @MockitoBean
    private KaeuferService kaeuferService;

    @MockitoBean
    private SecurityConfig securityConfig;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private ApiKeyService apiKeyService;

    private Auto createTestAuto() {
        var kennzeichen = new Kennzeichen("W123AB");
        var garantie = LocalDate.of(2025, 12, 31);
        var farbe = "Rot";
        var vorbesitzer = 1;
        var modell = new Modell("VW", "Golf", 150, 5, Karosserie.LIMOUSINE, Getriebe.AUTOMATIK);
        var kaeufer = new Kaeufer(
            "Max", 
            "Mustermann", 
            new Telefonnummer("+43123456789"),
            new Email("max@example.com"),
            new Adresse("Wien", "1010", "Teststrasse", "1")
        );
        kaeufer.setId(new Person.PersonId(1L));
        
        var auto = Auto.builder()
                .kennzeichen(kennzeichen)
                .garantie(garantie)
                .farbe(farbe)
                .vorbesitzer(vorbesitzer)
                .modell(modell)
                .besitzer(kaeufer)
                .build();
        auto.setAutoId(new Auto.AutoId(1L));
        return auto;
    }

    @Test
    @WithMockUser
    void index_should_show_all_autos() throws Exception {
        // Given
        var auto = createTestAuto();
        auto.setAutoId(new Auto.AutoId(1L));
        when(autoService.getAll()).thenReturn(List.of(auto));

        // When & Then
        mockMvc.perform(get("/autos")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("autos/index"))
                .andExpect(model().attribute("autos", List.of(auto)));
    }

    @Test
    @WithMockUser
    void index_with_single_auto_should_show_in_list() throws Exception {
        // Given
        var auto = createTestAuto();
        when(autoService.getAll()).thenReturn(List.of(auto));

        // When & Then
        mockMvc.perform(get("/autos")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("autos/index"))
                .andExpect(model().attribute("autos", List.of(auto)));
    }

    @Test
    @WithMockUser
    void index_with_no_autos_should_show_empty_list() throws Exception {
        // Given
        when(autoService.getAll()).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/autos")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("autos/index"))
                .andExpect(model().attribute("autos", Collections.emptyList()));
    }

    @Test
    @WithMockUser
    void show_should_display_auto_details() throws Exception {
        // Given
        var auto = createTestAuto();
        when(autoService.getAuto(1L)).thenReturn(Optional.of(auto));

        // When & Then
        mockMvc.perform(get("/autos/1")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("autos/show"))
                .andExpect(model().attribute("auto", auto));
    }

    @Test
    @WithMockUser
    void show_with_invalid_id_should_redirect_to_index() throws Exception {
        // Given
        when(autoService.getAuto(99L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/autos/99")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/autos"));
    }

    @Test
    @WithMockUser
    void new_should_show_create_form() throws Exception {
        // Given
        var kaeufer = createTestAuto().getBesitzer();
        when(kaeuferService.getAll()).thenReturn(List.of(kaeufer));

        // When & Then
        mockMvc.perform(get("/autos/new")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("autos/create"))
                .andExpect(model().attributeExists("newAuto"))
                .andExpect(model().attribute("getriebeList", Getriebe.values()))
                .andExpect(model().attribute("karosserieList", Karosserie.values()))
                .andExpect(model().attribute("existingPersons", List.of(kaeufer)));
    }

    @Test
    @WithMockUser
    void create_with_valid_data_should_save_auto() throws Exception {
        // Given
        var auto = createTestAuto();
        when(apiKeyService.validateApiKey("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")).thenReturn(Optional.of("GLOBAL_USER"));
        when(autoService.createAuto(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any())).thenReturn(auto);

        // When & Then
        mockMvc.perform(post("/autos")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")
                .param("kennzeichen", "W123AB")
                .param("farbe", "Rot")
                .param("vorbesitzer", "1")
                .param("marke", "VW")
                .param("modell", "Golf")
                .param("leistung", "150")
                .param("sitze", "5")
                .param("karosserie", "LIMOUSINE")
                .param("getriebe", "AUTOMATIK")
                .param("besitzerId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/autos"));

        verify(autoService).createAuto(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any());
    }

    @Test
    @WithMockUser
    void create_with_invalid_data_should_show_form_again() throws Exception {
        // When & Then
        mockMvc.perform(post("/autos")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "testApiKey")
                // Missing required fields
                .param("kennzeichen", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("autos/create"))
                .andExpect(model().attributeHasErrors("newAuto"));

        verify(autoService, never()).createAuto(any(), any());
    }

    @Test
    @WithMockUser
    void edit_should_show_update_form() throws Exception {
        // Given
        var auto = createTestAuto();
        when(autoService.getAuto(1L)).thenReturn(Optional.of(auto));

        // When & Then
        mockMvc.perform(get("/autos/1/edit")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("autos/edit"))
                .andExpect(model().attributeExists("editAuto"));
    }

    @Test
    @WithMockUser
    void update_with_valid_data_should_modify_auto() throws Exception {
        // Given
        var auto = createTestAuto();
        when(apiKeyService.validateApiKey("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")).thenReturn(Optional.of("GLOBAL_USER"));
        when(autoService.updateAutoFarbe(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any())).thenReturn(auto);
        when(autoService.updateAutoVorbesitzer(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any())).thenReturn(auto);

        // When & Then
        mockMvc.perform(post("/autos/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")
                .param("id", "1")
                .param("farbe", "Blau")
                .param("vorbesitzer", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/autos/1"));

        verify(autoService).updateAutoFarbe(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any());
        verify(autoService).updateAutoVorbesitzer(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any());
    }

    @Test
    @WithMockUser
    void update_with_invalid_data_should_show_form_again() throws Exception {
        // Given
        var auto = createTestAuto();

        // When & Then
        mockMvc.perform(post("/autos/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "testApiKey")
                .param("id", "1")
                .param("farbe", "") // Invalid: empty
                .param("vorbesitzer", "-1")) // Invalid: negative
                .andExpect(status().isOk())
                .andExpect(view().name("autos/edit"))
                .andExpect(model().attributeHasErrors("editAuto"));

        verify(autoService, never()).updateAutoFarbe(any(), any());
        verify(autoService, never()).updateAutoVorbesitzer(any(), any());
    }

    @Test
    @WithMockUser
    void delete_should_remove_auto() throws Exception {
        // Given
        when(apiKeyService.validateApiKey("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")).thenReturn(Optional.of("GLOBAL_USER"));
        doNothing().when(autoService).deleteAuto("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67", 1L);

        // When & Then
        mockMvc.perform(post("/autos/delete/1")
                .with(csrf())
                .header("X-API-KEY", "HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/autos"));

        verify(autoService).deleteAuto("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67", 1L);
    }
} 