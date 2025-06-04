package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.service.AutoService;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import com.example.ciuban_babatinca_pos.service.VertragService;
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

@WebMvcTest(VertragController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class VertragControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VertragService vertragService;

    @MockitoBean
    private AutoService autoService;

    @MockitoBean
    private KaeuferService kaeuferService;

    @MockitoBean
    private MitarbeiterService mitarbeiterService;

    @MockitoBean
    private SecurityConfig securityConfig;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private ApiKeyService apiKeyService;

    private Vertrag createTestVertrag() {
        // Create Auto
        var kennzeichen = new Kennzeichen("W123AB");
        var garantie = LocalDate.of(2025, 12, 31);
        var farbe = "Rot";
        var vorbesitzer = 1;
        var modell = new Modell("VW", "Golf", 150, 5, Karosserie.LIMOUSINE, Getriebe.AUTOMATIK);
        
        // Create Käufer
        var kaeufer = new Kaeufer(
            "Max",
            "Mustermann",
            new Telefonnummer("+43123456789"),
            new Email("max@example.com"),
            new Adresse("Wien", "1010", "Teststrasse", "1")
        );
        kaeufer.setId(new Person.PersonId(1L));

        // Create Auto with Käufer
        var auto = Auto.builder()
                .kennzeichen(kennzeichen)
                .garantie(garantie)
                .farbe(farbe)
                .vorbesitzer(vorbesitzer)
                .modell(modell)
                .besitzer(kaeufer)
                .build();
        auto.setAutoId(new Auto.AutoId(1L));

        // Create Verkäufer (Mitarbeiter)
        var verkaeufer = new Mitarbeiter(
            "Hans",
            "Verkäufer",
            new Telefonnummer("+43987654321"),
            new Email("hans@example.com"),
            MitarbeiterTyp.VERKAUEFER
        );
        verkaeufer.setId(new Person.PersonId(2L));

        // Create Vertrag
        var vertrag = Vertrag.builder()
                .auto(auto)
                .kaeufer(kaeufer)
                .verkaeufer(verkaeufer)
                .build();
        vertrag.setId(new Vertrag.VertragId(1L));
        return vertrag;
    }

    @Test
    @WithMockUser
    void index_should_show_all_vertraege() throws Exception {
        // Given
        var vertrag1 = createTestVertrag();
        var vertrag2 = createTestVertrag();
        vertrag2.setId(new Vertrag.VertragId(2L));
        when(vertragService.getAll()).thenReturn(List.of(vertrag1, vertrag2));

        // When & Then
        mockMvc.perform(get("/vertraege")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("vertraege/index"))
                .andExpect(model().attribute("vertraege", List.of(vertrag1, vertrag2)));
    }

    @Test
    @WithMockUser
    void index_with_single_vertrag_should_show_in_list() throws Exception {
        // Given
        var vertrag = createTestVertrag();
        when(vertragService.getAll()).thenReturn(List.of(vertrag));

        // When & Then
        mockMvc.perform(get("/vertraege")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("vertraege/index"))
                .andExpect(model().attribute("vertraege", List.of(vertrag)));
    }

    @Test
    @WithMockUser
    void index_with_no_vertraege_should_show_empty_list() throws Exception {
        // Given
        when(vertragService.getAll()).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/vertraege")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("vertraege/index"))
                .andExpect(model().attribute("vertraege", Collections.emptyList()));
    }

    @Test
    @WithMockUser
    void show_should_display_vertrag_details() throws Exception {
        // Given
        var vertrag = createTestVertrag();
        when(vertragService.getVertrag(1L)).thenReturn(Optional.of(vertrag));

        // When & Then
        mockMvc.perform(get("/vertraege/1")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("vertraege/show"))
                .andExpect(model().attribute("vertrag", vertrag));
    }

    @Test
    @WithMockUser
    void show_with_invalid_id_should_redirect_to_index() throws Exception {
        // Given
        when(vertragService.getVertrag(99L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/vertraege/99")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/vertraege"));
    }

    @Test
    @WithMockUser
    void new_should_show_create_form() throws Exception {
        // Given
        var vertrag = createTestVertrag();
        when(autoService.getAll()).thenReturn(List.of(vertrag.getAuto()));
        when(kaeuferService.getAll()).thenReturn(List.of(vertrag.getKaeufer()));
        when(mitarbeiterService.getAll()).thenReturn(List.of(vertrag.getVerkaeufer()));

        // When & Then
        mockMvc.perform(get("/vertraege/new")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("vertraege/create"))
                .andExpect(model().attributeExists("newVertrag"))
                .andExpect(model().attribute("autos", List.of(vertrag.getAuto())))
                .andExpect(model().attribute("kaeuferList", List.of(vertrag.getKaeufer())))
                .andExpect(model().attribute("mitarbeiterList", List.of(vertrag.getVerkaeufer())));
    }

    @Test
    @WithMockUser
    void create_with_valid_data_should_save_vertrag() throws Exception {
        // Given
        var vertrag = createTestVertrag();
        when(apiKeyService.validateApiKey("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")).thenReturn(Optional.of("GLOBAL_USER"));
        when(vertragService.createVertrag(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any())).thenReturn(vertrag);

        // When & Then
        mockMvc.perform(post("/vertraege")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")
                .param("autoId", "1")
                .param("kaeuferId", "1")
                .param("verkaeuferId", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/vertraege"));

        verify(vertragService).createVertrag(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any());
    }

    @Test
    @WithMockUser
    void create_with_invalid_data_should_show_form_again() throws Exception {
        // Given
        var vertrag = createTestVertrag();
        when(autoService.getAll()).thenReturn(List.of(vertrag.getAuto()));
        when(kaeuferService.getAll()).thenReturn(List.of(vertrag.getKaeufer()));
        when(mitarbeiterService.getAll()).thenReturn(List.of(vertrag.getVerkaeufer()));

        // When & Then
        mockMvc.perform(post("/vertraege")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "testApiKey")
                .param("autoId", "-1")
                .param("kaeuferId", "-1")
                .param("verkaeuferId", "-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("vertraege/create"))
                .andExpect(model().attributeHasErrors("newVertrag"))
                .andExpect(model().attribute("autos", List.of(vertrag.getAuto())))
                .andExpect(model().attribute("kaeuferList", List.of(vertrag.getKaeufer())))
                .andExpect(model().attribute("mitarbeiterList", List.of(vertrag.getVerkaeufer())));

        verify(vertragService, never()).createVertrag(any(), any());
    }

    @Test
    @WithMockUser
    void edit_should_show_update_form() throws Exception {
        // Given
        var vertrag = createTestVertrag();
        when(vertragService.getVertrag(1L)).thenReturn(Optional.of(vertrag));
        when(autoService.getAll()).thenReturn(List.of(vertrag.getAuto()));
        when(kaeuferService.getAll()).thenReturn(List.of(vertrag.getKaeufer()));
        when(mitarbeiterService.getAll()).thenReturn(List.of(vertrag.getVerkaeufer()));

        // When & Then
        mockMvc.perform(get("/vertraege/1/edit")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("vertraege/edit"))
                .andExpect(model().attributeExists("editVertrag"))
                .andExpect(model().attribute("autos", List.of(vertrag.getAuto())))
                .andExpect(model().attribute("kaeuferList", List.of(vertrag.getKaeufer())))
                .andExpect(model().attribute("mitarbeiterList", List.of(vertrag.getVerkaeufer())));
    }

    @Test
    @WithMockUser
    void update_with_valid_data_should_modify_vertrag() throws Exception {
        // Given
        var vertrag = createTestVertrag();
        when(vertragService.updateVertragAuto(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any())).thenReturn(vertrag);
        when(vertragService.updateVertragKaeufer(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any())).thenReturn(vertrag);

        // When & Then
        mockMvc.perform(post("/vertraege/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")
                .param("id", "1")
                .param("autoId", "2")
                .param("kaeuferId", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/vertraege/1"));

        verify(vertragService).updateVertragAuto(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any());
        verify(vertragService).updateVertragKaeufer(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any());
    }

    @Test
    @WithMockUser
    void update_with_invalid_data_should_show_form_again() throws Exception {
        // Given
        var vertrag = createTestVertrag();
        when(autoService.getAll()).thenReturn(List.of(vertrag.getAuto()));
        when(kaeuferService.getAll()).thenReturn(List.of(vertrag.getKaeufer()));
        when(mitarbeiterService.getAll()).thenReturn(List.of(vertrag.getVerkaeufer()));

        // When & Then
        mockMvc.perform(post("/vertraege/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "testApiKey")
                .param("id", "1")
                .param("autoId", "-1")
                .param("kaeuferId", "-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("vertraege/edit"))
                .andExpect(model().attributeHasErrors("editVertrag"))
                .andExpect(model().attribute("autos", List.of(vertrag.getAuto())))
                .andExpect(model().attribute("kaeuferList", List.of(vertrag.getKaeufer())))
                .andExpect(model().attribute("mitarbeiterList", List.of(vertrag.getVerkaeufer())));

        verify(vertragService, never()).updateVertragAuto(any(), any());
        verify(vertragService, never()).updateVertragKaeufer(any(), any());
    }

    @Test
    @WithMockUser
    void delete_should_remove_vertrag() throws Exception {
        // Given
        doNothing().when(vertragService).deleteVertrag("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67", 1L);

        // When & Then
        mockMvc.perform(post("/vertraege/delete/1")
                .with(csrf())
                .header("X-API-KEY", "HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/vertraege"));

        verify(vertragService).deleteVertrag("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67", 1L);
    }
} 