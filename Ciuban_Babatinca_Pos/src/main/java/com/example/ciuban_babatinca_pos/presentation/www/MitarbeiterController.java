package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterCreateCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateTelCommand;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import com.example.ciuban_babatinca_pos.presentation.www.forms.CreateMitarbeiterForm;
import com.example.ciuban_babatinca_pos.presentation.www.forms.UpdateMitarbeiterForm;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(MitarbeiterController.BASE_URL)
@RequiredArgsConstructor
public class MitarbeiterController implements RedirectForwardSupport {

    private final MitarbeiterService mitarbeiterService;

    public static final String BASE_URL      = "/mitarbeiter";
    public static final String ROUTE_INDEX   = "";
    public static final String ROUTE_SHOW    = "/{id}";
    public static final String ROUTE_NEW     = "/new";
    public static final String ROUTE_CREATE  = ROUTE_NEW;
    public static final String ROUTE_EDIT    = "/{id}/edit";
    public static final String ROUTE_UPDATE  = "/{id}";
    public static final String ROUTE_DELETE  = "/delete/{id}";

    /**
     * LISTE aller Mitarbeiter (HTML)
     * GET /mitarbeiter
     */
    @GetMapping(value = ROUTE_INDEX, produces = MediaType.TEXT_HTML_VALUE)
    public String index(Model model) {
        var mitarbeiterList = mitarbeiterService.getAll();
        if (mitarbeiterList.size() == 1) {
            model.addAttribute("mitarbeiter", mitarbeiterList.get(0));
            return "mitarbeiter/show";
        } else {
            model.addAttribute("mitarbeiterList", mitarbeiterList);
            return "mitarbeiter/index";
        }
    }

    /**
     * DETAIL-Ansicht eines Mitarbeiters (HTML)
     * GET /mitarbeiter/{id}
     */
    @GetMapping(value = ROUTE_SHOW, produces = MediaType.TEXT_HTML_VALUE)
    public String show(@PathVariable Long id, Model model) {
        return mitarbeiterService.getMitarbeiter(id)
                .map(m -> {
                    model.addAttribute("mitarbeiter", m);
                    return "mitarbeiter/show";
                })
                .orElse("mitarbeiter/index");
    }

    /**
     * Formular-Anzeige: Neuer Mitarbeiter erstellen (HTML)
     * GET /mitarbeiter/new
     */
    @GetMapping(value = ROUTE_NEW, produces = MediaType.TEXT_HTML_VALUE)
    public String showCreateForm(Model model) {
        model.addAttribute("newMitarbeiter", new CreateMitarbeiterForm());
        return "mitarbeiter/create";
    }

    /**
     * Formular-Verarbeitung: Neuer Mitarbeiter speichern (HTML-Redirect)
     * POST /mitarbeiter/new
     */
    @PostMapping(value = ROUTE_CREATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE)
    public String handleCreateForm(
            @Valid @ModelAttribute("newMitarbeiter") CreateMitarbeiterForm form,
            BindingResult result,
            Model model,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        if (result.hasErrors()) {
            return "mitarbeiter/create";
        }

        var createCmd = new MitarbeiterCreateCommand(
                form.getVorname(),
                form.getNachname(),
                form.getTelefonnummer(),
                form.getEmail(),
                form.getTyp()
        );
        mitarbeiterService.createMitarbeiter(apiKey, createCmd);

        return "redirect:" + BASE_URL;
    }

    /**
     * Formular-Anzeige: Mitarbeiter bearbeiten (HTML)
     * GET /mitarbeiter/{id}/edit
     */
    @GetMapping(value = ROUTE_EDIT, produces = MediaType.TEXT_HTML_VALUE)
    public String showEditForm(
            @PathVariable Long id,
            Model model
    ) {
        return mitarbeiterService.getMitarbeiter(id)
                .map(m -> {
                    UpdateMitarbeiterForm form = new UpdateMitarbeiterForm();
                    form.setId(m.getId().id());
                    form.setTelefonnummer(m.getTelefonnummer().value());
                    form.setEmail(m.getEmail().value());

                    model.addAttribute("editMitarbeiter", form);
                    return "mitarbeiter/edit";
                })
                .orElse("redirect:" + BASE_URL);
    }

    /**
     * Formular-Verarbeitung: Mitarbeiter aktualisieren (HTML-Redirect)
     * POST /mitarbeiter/{id}
     */
    @PostMapping(value = ROUTE_UPDATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE)
    public String handleUpdateForm(
            @PathVariable Long id,
            @Valid @ModelAttribute("editMitarbeiter") UpdateMitarbeiterForm form,
            BindingResult result,
            Model model,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        if (result.hasErrors()) {
            return "mitarbeiter/edit";
        }

        // Update Telefonnummer
        var telCmd = new MitarbeiterUpdateTelCommand(
                form.getId(),
                new Telefonnummer(form.getTelefonnummer())
        );
        mitarbeiterService.updateMitarbeiterTel(apiKey, telCmd);

        // Update Email
        var emailCmd = new MitarbeiterUpdateEmailCommand(
                form.getId(),
                new Email(form.getEmail())
        );
        mitarbeiterService.updateMitarbeiterEmail(apiKey, emailCmd);

        return "redirect:" + BASE_URL + "/" + form.getId();
    }

    /**
     * Mitarbeiter löschen (HTML-Redirect)
     * DELETE /mitarbeiter/{id}
     */
    @DeleteMapping(value = ROUTE_DELETE, produces = MediaType.TEXT_HTML_VALUE)
    public String deleteMitarbeiter(
            @PathVariable Long id,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        mitarbeiterService.deleteMitarbeiter(apiKey, id);
        return "redirect:" + BASE_URL;
    }
}
