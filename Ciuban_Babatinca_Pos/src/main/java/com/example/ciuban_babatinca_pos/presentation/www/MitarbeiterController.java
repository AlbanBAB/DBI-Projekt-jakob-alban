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
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${app.api-key}")
    private String apiKey;

    public static final String BASE_URL     = "/mitarbeiter";
    public static final String ROUTE_INDEX  = "";             // GET  /mitarbeiter
    public static final String ROUTE_SHOW   = "/{id}";        // GET  /mitarbeiter/{id}
    public static final String ROUTE_NEW    = "/new";         // GET  /mitarbeiter/new
    public static final String ROUTE_CREATE = "";             // POST /mitarbeiter
    public static final String ROUTE_EDIT   = "/{id}/edit";   // GET  /mitarbeiter/{id}/edit
    public static final String ROUTE_UPDATE = "/{id}";        // POST /mitarbeiter/{id}
    public static final String ROUTE_DELETE = "/delete/{id}"; // POST /mitarbeiter/delete/{id}

    // ──────────────────────────────────────────────────────────────────────────────
    // INDEX: Liste aller Mitarbeiter (HTML)
    // GET /mitarbeiter
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_INDEX, produces = MediaType.TEXT_HTML_VALUE)
    public String index(Model model) {
        System.out.println(">> MITARBEITER INDEX: Liste aller Mitarbeiter abrufen");
        var mitarbeiterList = mitarbeiterService.getAll();
        model.addAttribute("mitarbeiterList", mitarbeiterList);
        return "mitarbeiter/index";
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW: Einzelnen Mitarbeiter anzeigen (HTML)
    // GET /mitarbeiter/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_SHOW, produces = MediaType.TEXT_HTML_VALUE)
    public String show(@PathVariable Long id, Model model) {
        System.out.println(">> MITARBEITER SHOW: Zeige Mitarbeiter mit ID " + id);
        return mitarbeiterService.getMitarbeiter(id)
                .map(m -> {
                    System.out.println(">> MITARBEITER SHOW: Mitarbeiter gefunden, zeige Details");
                    model.addAttribute("mitarbeiter", m);
                    return "mitarbeiter/show";
                })
                .orElseGet(() -> {
                    System.out.println(">> MITARBEITER SHOW: Nicht gefunden, zurück zu /mitarbeiter");
                    return "redirect:" + BASE_URL;
                });
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW_CREATE_FORM: Formular „Neuer Mitarbeiter“ anzeigen (HTML)
    // GET /mitarbeiter/new
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_NEW, produces = MediaType.TEXT_HTML_VALUE)
    public String showCreateForm(Model model) {
        System.out.println(">> MITARBEITER SHOW_CREATE_FORM: Neues Mitarbeiter-Formular anzeigen");
        model.addAttribute("newMitarbeiter", new CreateMitarbeiterForm());
        return "mitarbeiter/create";
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // HANDLE_CREATE_FORM: Neuer Mitarbeiter speichern (HTML-Redirect)
    // POST /mitarbeiter
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(
            value    = ROUTE_CREATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE
    )
    public String handleCreateForm(
            @Valid @ModelAttribute("newMitarbeiter") CreateMitarbeiterForm form,
            BindingResult result,
            Model model
    ) {
        System.out.println(">> MITARBEITER HANDLE_CREATE_FORM: Verarbeite neues Mitarbeiter-Formular");
        System.out.println(">> MITARBEITER HANDLE_CREATE_FORM: apiKey = '" + apiKey + "'");

        if (result.hasErrors()) {
            System.out.println(">> MITARBEITER HANDLE_CREATE_FORM: Validierungsfehler, erneut Formular anzeigen");
            return "mitarbeiter/create";
        }

        var createCmd = new MitarbeiterCreateCommand(
                form.getVorname(),
                form.getNachname(),
                form.getTelefonnummer(),
                form.getEmail(),
                form.getTyp()
        );
        System.out.println(">> MITARBEITER HANDLE_CREATE_FORM: MitarbeiterCreateCommand erstellt. Nachname=" + form.getNachname());

        System.out.println(">> MITARBEITER HANDLE_CREATE_FORM: Rufe mitarbeiterService.createMitarbeiter");
        mitarbeiterService.createMitarbeiter(apiKey, createCmd);
        System.out.println(">> MITARBEITER HANDLE_CREATE_FORM: createMitarbeiter beendet, leite weiter zu /mitarbeiter");

        return "redirect:" + BASE_URL;
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW_EDIT_FORM: Formular „Mitarbeiter bearbeiten“ anzeigen (HTML)
    // GET /mitarbeiter/{id}/edit
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_EDIT, produces = MediaType.TEXT_HTML_VALUE)
    public String showEditForm(
            @PathVariable Long id,
            Model model
    ) {
        System.out.println(">> MITARBEITER SHOW_EDIT_FORM: Mitarbeiter-Formular bearbeiten für ID " + id);
        return mitarbeiterService.getMitarbeiter(id)
                .map(m -> {
                    System.out.println(">> MITARBEITER SHOW_EDIT_FORM: Mitarbeiter gefunden, fülle UpdateMitarbeiterForm");
                    UpdateMitarbeiterForm form = new UpdateMitarbeiterForm();
                    form.setId(m.getId().id());
                    form.setTelefonnummer(m.getTelefonnummer().value());
                    form.setEmail(m.getEmail().value());

                    model.addAttribute("editMitarbeiter", form);
                    return "mitarbeiter/edit";
                })
                .orElseGet(() -> {
                    System.out.println(">> MITARBEITER SHOW_EDIT_FORM: Nicht gefunden, zurück zu /mitarbeiter");
                    return "redirect:" + BASE_URL;
                });
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // HANDLE_UPDATE_FORM: Mitarbeiter‐Daten speichern (HTML‐Redirect)
    // POST /mitarbeiter/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(
            value    = ROUTE_UPDATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE
    )
    public String handleUpdateForm(
            @PathVariable Long id,
            @Valid @ModelAttribute("editMitarbeiter") UpdateMitarbeiterForm form,
            BindingResult result,
            Model model
    ) {
        System.out.println(">> MITARBEITER HANDLE_UPDATE_FORM: Verarbeite Aktualisierung für ID " + id);
        System.out.println(">> MITARBEITER HANDLE_UPDATE_FORM: apiKey = '" + apiKey + "'");

        if (result.hasErrors()) {
            System.out.println(">> MITARBEITER HANDLE_UPDATE_FORM: Validierungsfehler, erneut Edit-Formular anzeigen");
            return "mitarbeiter/edit";
        }

        // Update Telefonnummer
        var telCmd = new MitarbeiterUpdateTelCommand(
                form.getId(),
                new Telefonnummer(form.getTelefonnummer())
        );
        System.out.println(">> MITARBEITER HANDLE_UPDATE_FORM: MitarbeiterUpdateTelCommand erstellt");

        System.out.println(">> MITARBEITER HANDLE_UPDATE_FORM: Rufe mitarbeiterService.updateMitarbeiterTel");
        mitarbeiterService.updateMitarbeiterTel(apiKey, telCmd);
        System.out.println(">> MITARBEITER HANDLE_UPDATE_FORM: updateMitarbeiterTel beendet");

        // Update Email
        var emailCmd = new MitarbeiterUpdateEmailCommand(
                form.getId(),
                new Email(form.getEmail())
        );
        System.out.println(">> MITARBEITER HANDLE_UPDATE_FORM: MitarbeiterUpdateEmailCommand erstellt");

        System.out.println(">> MITARBEITER HANDLE_UPDATE_FORM: Rufe mitarbeiterService.updateMitarbeiterEmail");
        mitarbeiterService.updateMitarbeiterEmail(apiKey, emailCmd);
        System.out.println(">> MITARBEITER HANDLE_UPDATE_FORM: updateMitarbeiterEmail beendet");

        System.out.println(">> MITARBEITER HANDLE_UPDATE_FORM: Fertig, leite weiter zu /mitarbeiter/" + form.getId());
        return "redirect:" + BASE_URL + "/" + form.getId();
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // DELETE per einfachem POST (kein HiddenHttpMethodFilter nötig)
    // POST /mitarbeiter/delete/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(value = "/delete/{id}", produces = MediaType.TEXT_HTML_VALUE)
    public String deleteMitarbeiterViaPost(
            @PathVariable Long id
    ) {
        System.out.println(">> MITARBEITER DELETE_VIA_POST: Lösche Mitarbeiter-ID " + id);
        mitarbeiterService.deleteMitarbeiter(apiKey, id);
        System.out.println(">> MITARBEITER DELETE_VIA_POST: deleteMitarbeiter beendet, leite weiter zu /mitarbeiter");
        return "redirect:" + BASE_URL;
    }
}
