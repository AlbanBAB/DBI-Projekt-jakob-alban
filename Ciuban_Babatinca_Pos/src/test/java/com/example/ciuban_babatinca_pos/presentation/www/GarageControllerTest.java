package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.service.GarageService;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
import com.example.ciuban_babatinca_pos.springsecurity.SecurityConfig;
import com.example.ciuban_babatinca_pos.springsecurity.TokenService;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(GarageController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class GarageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GarageService garageService;

    @MockitoBean
    private MitarbeiterService mitarbeiterService;

    @MockitoBean
    private SecurityConfig securityConfig;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private ApiKeyService apiKeyService;

    private Garage createTestGarage() {
        var bezeichnung = "Testgarage";
        var plaetze = 50;
        var adresse = new Adresse("Wien", "1010", "Teststrasse", "1");
        var aufsicht = new Mitarbeiter(
            "Max",
            "Mustermann",
            new Telefonnummer("+43123456789"),
            new Email("max@example.com"),
            MitarbeiterTyp.AUFSICHT
        );
        aufsicht.setId(new Person.PersonId(1L));

        var garage = Garage.builder()
                .bezeichnung(bezeichnung)
                .plaetze(plaetze)
                .adresse(adresse)
                .aufsicht(aufsicht)
                .build();
        garage.setId(new Garage.GarageID(1L));
        return garage;
    }

    @Test
    @WithMockUser
    void index_should_show_all_garagen() throws Exception {
        // Given
        var garage = createTestGarage();
        when(garageService.getAll()).thenReturn(List.of(garage));

        // When & Then
        mockMvc.perform(get("/garagen")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("garagen/index"))
                .andExpect(model().attribute("garagen", List.of(garage)));
    }

    @Test
    @WithMockUser
    void index_with_single_garage_should_show_in_list() throws Exception {
        // Given
        var garage = createTestGarage();
        when(garageService.getAll()).thenReturn(List.of(garage));

        // When & Then
        mockMvc.perform(get("/garagen")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("garagen/index"))
                .andExpect(model().attribute("garagen", List.of(garage)));
    }

    @Test
    @WithMockUser
    void index_with_no_garagen_should_show_empty_list() throws Exception {
        // Given
        when(garageService.getAll()).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/garagen")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("garagen/index"))
                .andExpect(model().attribute("garagen", Collections.emptyList()));
    }

    @Test
    @WithMockUser
    void show_should_display_garage_details() throws Exception {
        // Given
        var garage = createTestGarage();
        when(garageService.getGarage(1L)).thenReturn(Optional.of(garage));

        // When & Then
        mockMvc.perform(get("/garagen/1")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("garagen/show"))
                .andExpect(model().attribute("garage", garage));
    }

    @Test
    @WithMockUser
    void show_with_invalid_id_should_redirect_to_index() throws Exception {
        // Given
        when(garageService.getGarage(99L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/garagen/99")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/garagen"));
    }

    @Test
    @WithMockUser
    void new_should_show_create_form() throws Exception {
        // Given
        var mitarbeiter = createTestGarage().getAufsicht();
        when(mitarbeiterService.getAll()).thenReturn(List.of(mitarbeiter));

        // When & Then
        mockMvc.perform(get("/garagen/new")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("garagen/create"))
                .andExpect(model().attributeExists("newGarage"))
                .andExpect(model().attribute("mitarbeiterList", List.of(mitarbeiter)));
    }

    @Test
    @WithMockUser
    void create_with_valid_data_should_save_garage() throws Exception {
        // Given
        var garage = createTestGarage();
        when(garageService.createGarage(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any())).thenReturn(garage);

        // When & Then
        mockMvc.perform(post("/garagen")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")
                .param("bezeichnung", "Testgarage")
                .param("plaetze", "50")
                .param("strasse", "Teststrasse")
                .param("hausnummer", "1")
                .param("plz", "1010")
                .param("ort", "Wien")
                .param("aufsichtId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/garagen"));

        verify(garageService).createGarage(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any());
    }

    @Test
    @WithMockUser
    void create_with_invalid_data_should_show_form_again() throws Exception {
        // Given
        var mitarbeiter = createTestGarage().getAufsicht();
        when(mitarbeiterService.getAll()).thenReturn(List.of(mitarbeiter));

        // When & Then
        mockMvc.perform(post("/garagen")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "testApiKey")
                // Missing required fields
                .param("bezeichnung", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("garagen/create"))
                .andExpect(model().attributeHasErrors("newGarage"))
                .andExpect(model().attribute("mitarbeiterList", List.of(mitarbeiter)));

        verify(garageService, never()).createGarage(any(), any());
    }

    @Test
    @WithMockUser
    void edit_should_show_update_form() throws Exception {
        // Given
        var garage = createTestGarage();
        var mitarbeiter = garage.getAufsicht();
        when(garageService.getGarage(1L)).thenReturn(Optional.of(garage));
        when(mitarbeiterService.getAll()).thenReturn(List.of(mitarbeiter));

        // When & Then
        mockMvc.perform(get("/garagen/1/edit")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("garagen/edit"))
                .andExpect(model().attributeExists("editGarage"))
                .andExpect(model().attribute("mitarbeiterList", List.of(mitarbeiter)));
    }

    @Test
    @WithMockUser
    void update_with_valid_data_should_modify_garage() throws Exception {
        // Given
        var garage = createTestGarage();
        when(apiKeyService.validateApiKey("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")).thenReturn(Optional.of("GLOBAL_USER"));
        when(garageService.updateGaragemitarbeiter(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any())).thenReturn(garage);

        // When & Then
        mockMvc.perform(post("/garagen/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")
                .param("id", "1")
                .param("aufsichtId", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/garagen/1"));

        verify(garageService).updateGaragemitarbeiter(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any());
    }

    @Test
    @WithMockUser
    void update_with_invalid_data_should_show_form_again() throws Exception {
        // Given
        var mitarbeiter = createTestGarage().getAufsicht();
        when(mitarbeiterService.getAll()).thenReturn(List.of(mitarbeiter));

        // When & Then
        mockMvc.perform(post("/garagen/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "testApiKey")
                .param("id", "1")
                .param("aufsichtId", "-1")) // Invalid ID
                .andExpect(status().isOk())
                .andExpect(view().name("garagen/edit"))
                .andExpect(model().attributeHasErrors("editGarage"))
                .andExpect(model().attribute("mitarbeiterList", List.of(mitarbeiter)));

        verify(garageService, never()).updateGaragemitarbeiter(any(), any());
    }

    @Test
    @WithMockUser
    void delete_should_remove_garage() throws Exception {
        // Given
        when(apiKeyService.validateApiKey("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")).thenReturn(Optional.of("GLOBAL_USER"));
        doNothing().when(garageService).deleteGarage("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67", 1L);

        // When & Then
        mockMvc.perform(post("/garagen/delete/1")
                .with(csrf())
                .header("X-API-KEY", "HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/garagen"));

        verify(garageService).deleteGarage("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67", 1L);
    }
} 