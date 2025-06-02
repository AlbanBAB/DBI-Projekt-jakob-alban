package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragCreateCommand;
import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragUpdateAutoCommand;
import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragUpdateKaeuferCommand;
import com.example.ciuban_babatinca_pos.presentation.www.forms.CreateVertragForm;
import com.example.ciuban_babatinca_pos.presentation.www.forms.UpdateVertragForm;
import com.example.ciuban_babatinca_pos.service.AutoService;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import com.example.ciuban_babatinca_pos.service.VertragService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(VertragController.BASE_URL)
@RequiredArgsConstructor
public class VertragController implements RedirectForwardSupport {

    private final VertragService vertragService;
    private final AutoService autoService;
    private final KaeuferService kaeuferService;
    private final MitarbeiterService mitarbeiterService;

    /**
     * Liest den API-Key beim Start aus application.properties:
     *   app.api-key=HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67
     */
    @Value("${app.api-key}")
    private String apiKey;

    public static final String BASE_URL     = "/vertraege";
    public static final String ROUTE_INDEX  = "";        // GET  /vertraege
    public static final String ROUTE_SHOW   = "/{id}";   // GET  /vertraege/{id}
    public static final String ROUTE_NEW    = "/new";    // GET  /vertraege/new
    public static final String ROUTE_CREATE = "";        // POST /vertraege
    public static final String ROUTE_EDIT   = "/{id}/edit"; // GET  /vertraege/{id}/edit
    public static final String ROUTE_UPDATE = "/{id}";    // POST /vertraege/{id}
    public static final String ROUTE_DELETE = "/delete/{id}"; // POST /vertraege/delete/{id}

    // ──────────────────────────────────────────────────────────────────────────────
    // INDEX: Liste aller Verträge (HTML)
    // GET /vertraege
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_INDEX, produces = MediaType.TEXT_HTML_VALUE)
    public String index(Model model) {
        System.out.println(">> VERTRAG INDEX: Liste aller Verträge abrufen");
        var vertragList = vertragService.getAll();
        model.addAttribute("vertraege", vertragList);
        return "vertraege/index";
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW: Einzelnen Vertrag anzeigen (HTML)
    // GET /vertraege/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_SHOW, produces = MediaType.TEXT_HTML_VALUE)
    public String show(@PathVariable Long id, Model model) {
        System.out.println(">> VERTRAG SHOW: Zeige Vertrag mit ID " + id);
        return vertragService.getVertrag(id)
                .map(v -> {
                    System.out.println(">> VERTRAG SHOW: Vertrag gefunden");
                    model.addAttribute("vertrag", v);
                    return "vertraege/show";
                })
                .orElseGet(() -> {
                    System.out.println(">> VERTRAG SHOW: Vertrag nicht gefunden, zurück zu /vertraege");
                    return "redirect:" + BASE_URL;
                });
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW_CREATE_FORM: Formular „Neuer Vertrag“ anzeigen (HTML)
    // GET /vertraege/new
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_NEW, produces = MediaType.TEXT_HTML_VALUE)
    public String showCreateForm(Model model) {
        System.out.println(">> VERTRAG SHOW_CREATE_FORM: Neues Vertrag-Formular anzeigen");
        model.addAttribute("newVertrag", new CreateVertragForm());
        model.addAttribute("autos", autoService.getAll());
        model.addAttribute("kaeuferList", kaeuferService.getAll());
        model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
        return "vertraege/create";
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // HANDLE_CREATE_FORM: Neuen Vertrag speichern (HTML-Redirect)
    // POST /vertraege
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(
            value    = ROUTE_CREATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE
    )
    public String handleCreateForm(
            @Valid @ModelAttribute("newVertrag") CreateVertragForm form,
            BindingResult result,
            Model model
    ) {
        System.out.println(">> VERTRAG HANDLE_CREATE_FORM: Verarbeite neues Vertrag-Formular");
        System.out.println(">> VERTRAG HANDLE_CREATE_FORM: apiKey = '" + apiKey + "'");

        if (result.hasErrors()) {
            System.out.println(">> VERTRAG HANDLE_CREATE_FORM: Validierungsfehler, erneut Create-Formular anzeigen");
            model.addAttribute("autos", autoService.getAll());
            model.addAttribute("kaeuferList", kaeuferService.getAll());
            model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
            return "vertraege/create";
        }

        var createCmd = new VertragCreateCommand(
                form.getAutoId(),
                form.getKaeuferId(),
                form.getVerkaeuferId()
        );
        System.out.println(">> VERTRAG HANDLE_CREATE_FORM: VertragCreateCommand erstellt (Auto="
                + form.getAutoId() + ", Käufer=" + form.getKaeuferId() + ", Verkäufer=" + form.getVerkaeuferId() + ")");

        System.out.println(">> VERTRAG HANDLE_CREATE_FORM: Rufe vertragService.createVertrag");
        vertragService.createVertrag(apiKey, createCmd);
        System.out.println(">> VERTRAG HANDLE_CREATE_FORM: createVertrag beendet, leite weiter zu /vertraege");

        return "redirect:" + BASE_URL;
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW_EDIT_FORM: Formular „Vertrag bearbeiten“ anzeigen (HTML)
    // GET /vertraege/{id}/edit
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_EDIT, produces = MediaType.TEXT_HTML_VALUE)
    public String showEditForm(
            @PathVariable Long id,
            Model model
    ) {
        System.out.println(">> VERTRAG SHOW_EDIT_FORM: Vertrag-Formular bearbeiten für ID " + id);
        return vertragService.getVertrag(id)
                .map(v -> {
                    System.out.println(">> VERTRAG SHOW_EDIT_FORM: Vertrag gefunden, fülle UpdateVertragForm");
                    UpdateVertragForm form = new UpdateVertragForm();
                    form.setId(v.getId().id());
                    form.setAutoId(v.getAuto().getAutoId().id());
                    form.setKaeuferId(v.getKaeufer().getId().id());
                    // (Verkäufer bleibt unverändert hier)

                    model.addAttribute("editVertrag", form);
                    model.addAttribute("autos", autoService.getAll());
                    model.addAttribute("kaeuferList", kaeuferService.getAll());
                    model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
                    return "vertraege/edit";
                })
                .orElseGet(() -> {
                    System.out.println(">> VERTRAG SHOW_EDIT_FORM: Nicht gefunden, zurück zu /vertraege");
                    return "redirect:" + BASE_URL;
                });
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // HANDLE_UPDATE_FORM: Vertrag-Daten speichern (HTML-Redirect)
    // POST /vertraege/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(
            value    = ROUTE_UPDATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE
    )
    public String handleUpdateForm(
            @PathVariable Long id,
            @Valid @ModelAttribute("editVertrag") UpdateVertragForm form,
            BindingResult result,
            Model model
    ) {
        System.out.println(">> VERTRAG HANDLE_UPDATE_FORM: Verarbeite Aktualisierung für ID " + id);
        System.out.println(">> VERTRAG HANDLE_UPDATE_FORM: apiKey = '" + apiKey + "'");

        if (result.hasErrors()) {
            System.out.println(">> VERTRAG HANDLE_UPDATE_FORM: Validierungsfehler, erneut Edit-Formular anzeigen");
            model.addAttribute("autos", autoService.getAll());
            model.addAttribute("kaeuferList", kaeuferService.getAll());
            model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
            return "vertraege/edit";
        }

        // Update des Autos
        var autoCmd = new VertragUpdateAutoCommand(
                form.getId(),
                form.getAutoId()
        );
        System.out.println(">> VERTRAG HANDLE_UPDATE_FORM: VertragUpdateAutoCommand erstellt");
        vertragService.updateVertragAuto(apiKey, autoCmd);
        System.out.println(">> VERTRAG HANDLE_UPDATE_FORM: updateVertragAuto beendet");

        // Update des Käufers
        var kaeuferCmd = new VertragUpdateKaeuferCommand(
                form.getId(),
                form.getKaeuferId()
        );
        System.out.println(">> VERTRAG HANDLE_UPDATE_FORM: VertragUpdateKaeuferCommand erstellt");
        vertragService.updateVertragKaeufer(apiKey, kaeuferCmd);
        System.out.println(">> VERTRAG HANDLE_UPDATE_FORM: updateVertragKaeufer beendet");

        System.out.println(">> VERTRAG HANDLE_UPDATE_FORM: Fertig, leite weiter zu /vertraege/" + form.getId());
        return "redirect:" + BASE_URL + "/" + form.getId();
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // DELETE per einfachem POST (kein HiddenHttpMethodFilter nötig)
    // POST /vertraege/delete/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(value = "/delete/{id}", produces = MediaType.TEXT_HTML_VALUE)
    public String deleteVertragViaPost(@PathVariable Long id) {
        System.out.println(">> VERTRAG DELETE_VIA_POST: Lösche Vertrag-ID " + id);
        vertragService.deleteVertrag(apiKey, id);
        System.out.println(">> VERTRAG DELETE_VIA_POST: deleteVertrag beendet, leite weiter zu /vertraege");
        return "redirect:" + BASE_URL;
    }
}
