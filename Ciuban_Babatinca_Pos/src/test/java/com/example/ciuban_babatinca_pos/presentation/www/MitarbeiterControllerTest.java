package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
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

@WebMvcTest(MitarbeiterController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class MitarbeiterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MitarbeiterService mitarbeiterService;

    private Mitarbeiter createTestMitarbeiter() {
        var mitarbeiter = new Mitarbeiter(
            "Max",
            "Mustermann",
            new Telefonnummer("+43123456789"),
            new Email("max@example.com"),
            MitarbeiterTyp.MANAGER
        );
        mitarbeiter.setId(new Person.PersonId(1L));
        return mitarbeiter;
    }

    @Test
    @WithMockUser
    void index_should_show_all_mitarbeiter() throws Exception {
        // Given
        var mitarbeiter1 = createTestMitarbeiter();
        var mitarbeiter2 = new Mitarbeiter(
            "Anna",
            "Schmidt",
            new Telefonnummer("+43987654321"),
            new Email("anna@example.com"),
            MitarbeiterTyp.VERKAUEFER
        );
        mitarbeiter2.setId(new Person.PersonId(2L));
        
        when(mitarbeiterService.getAll()).thenReturn(List.of(mitarbeiter1, mitarbeiter2));

        // When & Then
        mockMvc.perform(get("/mitarbeiter")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("mitarbeiter/index"))
                .andExpect(model().attribute("mitarbeiterList", List.of(mitarbeiter1, mitarbeiter2)));
    }

    @Test
    @WithMockUser
    void index_with_single_mitarbeiter_should_show_in_list() throws Exception {
        // Given
        var mitarbeiter = createTestMitarbeiter();
        when(mitarbeiterService.getAll()).thenReturn(List.of(mitarbeiter));

        // When & Then
        mockMvc.perform(get("/mitarbeiter")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("mitarbeiter/index"))
                .andExpect(model().attribute("mitarbeiterList", List.of(mitarbeiter)));
    }

    @Test
    @WithMockUser
    void index_with_no_mitarbeiter_should_show_empty_list() throws Exception {
        // Given
        when(mitarbeiterService.getAll()).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/mitarbeiter")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("mitarbeiter/index"))
                .andExpect(model().attribute("mitarbeiterList", Collections.emptyList()));
    }

    @Test
    @WithMockUser
    void show_should_display_mitarbeiter_details() throws Exception {
        // Given
        var mitarbeiter = createTestMitarbeiter();
        when(mitarbeiterService.getMitarbeiter(1L)).thenReturn(Optional.of(mitarbeiter));

        // When & Then
        mockMvc.perform(get("/mitarbeiter/1")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("mitarbeiter/show"))
                .andExpect(model().attribute("mitarbeiter", mitarbeiter));
    }

    @Test
    @WithMockUser
    void show_with_invalid_id_should_redirect_to_index() throws Exception {
        // Given
        when(mitarbeiterService.getMitarbeiter(99L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/mitarbeiter/99")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mitarbeiter"));
    }

    @Test
    @WithMockUser
    void new_should_show_create_form() throws Exception {
        // When & Then
        mockMvc.perform(get("/mitarbeiter/new")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("mitarbeiter/create"))
                .andExpect(model().attributeExists("newMitarbeiter"));
    }

    @Test
    @WithMockUser
    void create_with_valid_data_should_save_mitarbeiter() throws Exception {
        // Given
        var mitarbeiter = createTestMitarbeiter();
        when(mitarbeiterService.createMitarbeiter(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any())).thenReturn(mitarbeiter);

        // When & Then
        mockMvc.perform(post("/mitarbeiter")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "testApiKey")
                .param("vorname", "Max")
                .param("nachname", "Mustermann")
                .param("telefonnummer", "+43123456789")
                .param("email", "max@example.com")
                .param("typ", "MANAGER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mitarbeiter"));

        verify(mitarbeiterService).createMitarbeiter(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any());
    }

    @Test
    @WithMockUser
    void create_with_invalid_data_should_show_form_again() throws Exception {
        // When & Then
        mockMvc.perform(post("/mitarbeiter")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "testApiKey")
                // Missing required fields
                .param("vorname", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("mitarbeiter/create"))
                .andExpect(model().attributeHasErrors("newMitarbeiter"));

        verify(mitarbeiterService, never()).createMitarbeiter(any(), any());
    }

    @Test
    @WithMockUser
    void edit_should_show_update_form() throws Exception {
        // Given
        var mitarbeiter = createTestMitarbeiter();
        when(mitarbeiterService.getMitarbeiter(1L)).thenReturn(Optional.of(mitarbeiter));

        // When & Then
        mockMvc.perform(get("/mitarbeiter/1/edit")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("mitarbeiter/edit"))
                .andExpect(model().attributeExists("editMitarbeiter"));
    }

    @Test
    @WithMockUser
    void update_with_valid_data_should_modify_mitarbeiter() throws Exception {
        // Given
        var mitarbeiter = createTestMitarbeiter();
        when(mitarbeiterService.updateMitarbeiterTel(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any())).thenReturn(mitarbeiter);
        when(mitarbeiterService.updateMitarbeiterEmail(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any())).thenReturn(mitarbeiter);

        // When & Then
        mockMvc.perform(post("/mitarbeiter/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67")
                .param("id", "1")
                .param("telefonnummer", "+43987654321")
                .param("email", "max.new@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mitarbeiter/1"));

        verify(mitarbeiterService).updateMitarbeiterTel(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any());
        verify(mitarbeiterService).updateMitarbeiterEmail(eq("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67"), any());
    }

    @Test
    @WithMockUser
    void update_with_invalid_data_should_show_form_again() throws Exception {
        // When & Then
        mockMvc.perform(post("/mitarbeiter/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("X-API-KEY", "testApiKey")
                .param("id", "1")
                .param("telefonnummer", "") // Invalid: empty
                .param("email", "invalid-email")) // Invalid: not an email
                .andExpect(status().isOk())
                .andExpect(view().name("mitarbeiter/edit"))
                .andExpect(model().attributeHasErrors("editMitarbeiter"));

        verify(mitarbeiterService, never()).updateMitarbeiterTel(any(), any());
        verify(mitarbeiterService, never()).updateMitarbeiterEmail(any(), any());
    }

    @Test
    @WithMockUser
    void delete_should_remove_mitarbeiter() throws Exception {
        // Given
        doNothing().when(mitarbeiterService).deleteMitarbeiter("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67", 1L);

        // When & Then
        mockMvc.perform(post("/mitarbeiter/delete/1")
                .with(csrf())
                .header("X-API-KEY", "testApiKey"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mitarbeiter"));

        verify(mitarbeiterService).deleteMitarbeiter("HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67", 1L);
    }
} 