package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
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

@WebMvcTest(KaeuferController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class KaeuferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private KaeuferService kaeuferService;

    @MockitoBean
    private SecurityConfig securityConfig;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private ApiKeyService apiKeyService;

    private Kaeufer createTestKaeufer() {
        var kaeufer = new Kaeufer(
            "Max", 
            "Mustermann", 
            new Telefonnummer("+43123456789"),
            new Email("max@example.com"),
            new Adresse("Wien", "1050", "Spengergasse", "20")
        );
        kaeufer.setId(new Person.PersonId(1L));
        return kaeufer;
    }

    @Test
    @WithMockUser
    void update_with_valid_data_should_modify_kaeufer() throws Exception {
        // Given
        var kaeufer = createTestKaeufer();
        when(apiKeyService.validateApiKey("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")).thenReturn(Optional.of("GLOBAL_USER"));
        when(kaeuferService.updateKaeuferAdresse(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any())).thenReturn(kaeufer);

        // When & Then
        mockMvc.perform(post("/kaeufer/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")
                .param("id", "1")
                .param("strasse", "Spengergasse")
                .param("hausnummer", "20")
                .param("plz", "1050")
                .param("ort", "Wien"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/kaeufer/1"));

        verify(kaeuferService).updateKaeuferAdresse(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any());
    }

    @Test
    @WithMockUser
    void update_with_invalid_data_should_show_form_again() throws Exception {
        // When & Then
        mockMvc.perform(post("/kaeufer/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "testApiKey")
                .param("id", "1")
                .param("strasse", "") // Invalid: empty
                .param("hausnummer", "") // Invalid: empty
                .param("plz", "") // Invalid: empty
                .param("ort", "")) // Invalid: empty
                .andExpect(status().isOk())
                .andExpect(view().name("kaeufer/edit"))
                .andExpect(model().attributeHasErrors("editKaeufer"));

        verify(kaeuferService, never()).updateKaeuferAdresse(any(), any());
    }

    @Test
    @WithMockUser
    void index_should_show_all_kaeufer() throws Exception {
        // Given
        var kaeufer1 = createTestKaeufer();
        var kaeufer2 = new Kaeufer(
            "Anna", 
            "Test", 
            new Telefonnummer("+43987654321"),
            new Email("anna@example.com"),
            new Adresse("Wien", "1050", "Spengergasse", "22")
        );
        kaeufer2.setId(new Person.PersonId(2L));
        
        when(kaeuferService.getAll()).thenReturn(List.of(kaeufer1, kaeufer2));

        // When & Then
        mockMvc.perform(get("/kaeufer")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("kaeufer/index"))
                .andExpect(model().attribute("kaeuferList", List.of(kaeufer1, kaeufer2)));
    }

    @Test
    @WithMockUser
    void index_with_single_kaeufer_should_show_in_list() throws Exception {
        // Given
        var kaeufer = createTestKaeufer();
        when(kaeuferService.getAll()).thenReturn(List.of(kaeufer));

        // When & Then
        mockMvc.perform(get("/kaeufer")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("kaeufer/index"))
                .andExpect(model().attribute("kaeuferList", List.of(kaeufer)));
    }

    @Test
    @WithMockUser
    void show_should_display_kaeufer_details() throws Exception {
        // Given
        var kaeufer = createTestKaeufer();
        when(kaeuferService.getKaeufer(1L)).thenReturn(Optional.of(kaeufer));

        // When & Then
        mockMvc.perform(get("/kaeufer/1")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("kaeufer/show"))
                .andExpect(model().attribute("kaeufer", kaeufer));
    }

    @Test
    @WithMockUser
    void show_should_redirect_to_index_when_kaeufer_not_found() throws Exception {
        // Given
        when(kaeuferService.getKaeufer(1L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/kaeufer/1")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/kaeufer"));
    }

    @Test
    @WithMockUser
    void showCreateForm_should_display_empty_form() throws Exception {
        // When & Then
        mockMvc.perform(get("/kaeufer/new")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("kaeufer/create"))
                .andExpect(model().attributeExists("newKaeufer"));
    }

    @Test
    @WithMockUser
    void showEditForm_should_display_form_with_kaeufer_data() throws Exception {
        // Given
        var kaeufer = createTestKaeufer();
        when(kaeuferService.getKaeufer(1L)).thenReturn(Optional.of(kaeufer));

        // When & Then
        mockMvc.perform(get("/kaeufer/1/edit")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("kaeufer/edit"))
                .andExpect(model().attributeExists("editKaeufer"));
    }

    @Test
    @WithMockUser
    void showEditForm_should_redirect_to_index_when_kaeufer_not_found() throws Exception {
        // Given
        when(kaeuferService.getKaeufer(1L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/kaeufer/1/edit")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/kaeufer"));
    }

    @Test
    @WithMockUser
    void create_with_valid_data_should_save_kaeufer() throws Exception {
        // Given
        var kaeufer = createTestKaeufer();
        when(apiKeyService.validateApiKey("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")).thenReturn(Optional.of("GLOBAL_USER"));
        when(kaeuferService.createKaeufer(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any())).thenReturn(kaeufer);

        // When & Then
        mockMvc.perform(post("/kaeufer")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")
                .param("vorname", "Max")
                .param("nachname", "Mustermann")
                .param("telefonnummer", "+43123456789")
                .param("email", "max@example.com")
                .param("strasse", "Spengergasse")
                .param("hausnummer", "20")
                .param("plz", "1050")
                .param("ort", "Wien"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/kaeufer"));

        verify(kaeuferService).createKaeufer(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any());
    }

    @Test
    @WithMockUser
    void create_with_invalid_data_should_show_form_again() throws Exception {
        // When & Then
        mockMvc.perform(post("/kaeufer")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "testApiKey")
                .param("vorname", "") // Invalid: empty
                .param("nachname", "") // Invalid: empty
                .param("telefonnummer", "") // Invalid: empty
                .param("email", "invalid-email") // Invalid format
                .param("strasse", "") // Invalid: empty
                .param("hausnummer", "") // Invalid: empty
                .param("plz", "") // Invalid: empty
                .param("ort", "")) // Invalid: empty
                .andExpect(status().isOk())
                .andExpect(view().name("kaeufer/create"))
                .andExpect(model().attributeHasErrors("newKaeufer"));

        verify(kaeuferService, never()).createKaeufer(any(), any());
    }

    @Test
    @WithMockUser
    void delete_should_remove_kaeufer() throws Exception {
        // Given
        when(apiKeyService.validateApiKey("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")).thenReturn(Optional.of("GLOBAL_USER"));
        doNothing().when(kaeuferService).deleteKaeufer("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67", 1L);

        // When & Then
        mockMvc.perform(post("/kaeufer/delete/1")
                .with(csrf())
                .header("X-API-KEY", "HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/kaeufer"));

        verify(kaeuferService).deleteKaeufer("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67", 1L);
    }

    @Test
    @WithMockUser
    void index_with_no_kaeufer_should_show_empty_list() throws Exception {
        // Given
        when(kaeuferService.getAll()).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/kaeufer")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("kaeufer/index"))
                .andExpect(model().attribute("kaeuferList", Collections.emptyList()));
    }
} 