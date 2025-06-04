package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageCreateCommand;
import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageUpdateAufsichtCommand;
import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.presentation.www.forms.CreateGarageForm;
import com.example.ciuban_babatinca_pos.presentation.www.forms.UpdateGarageForm;
import com.example.ciuban_babatinca_pos.service.GarageService;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(GarageController.BASE_URL)
@RequiredArgsConstructor
public class GarageController implements RedirectForwardSupport {

    private final GarageService garageService;
    private final MitarbeiterService mitarbeiterService;

    /**
     * Liest den API-Key beim Start aus application.properties (analog zum AutoController):
     *   app.api-key=HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67
     */
    @Value("${app.api-key}")
    private String apiKey;

    public static final String BASE_URL     = "/garagen";
    public static final String ROUTE_INDEX  = "";            // GET  /garagen
    public static final String ROUTE_SHOW   = "/{id}";       // GET  /garagen/{id}
    public static final String ROUTE_NEW    = "/new";        // GET  /garagen/new
    public static final String ROUTE_CREATE = "";            // POST /garagen
    public static final String ROUTE_EDIT   = "/{id}/edit";  // GET  /garagen/{id}/edit
    public static final String ROUTE_UPDATE = "/{id}";       // POST /garagen/{id}
    public static final String ROUTE_DELETE = "/delete/{id}";// POST /garagen/delete/{id}

    // ──────────────────────────────────────────────────────────────────────────────
    // INDEX: Liste aller Garagen anzeigen
    // GET /garagen
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_INDEX, produces = MediaType.TEXT_HTML_VALUE)
    public String index(Model model) {
        System.out.println(">> GARAGE INDEX aufgerufen: Liste aller Garagen abrufen");
        var garagen = garageService.getAll();
        model.addAttribute("garagen", garagen);
        return "garagen/index";
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW: Einzelne Garage anzeigen
    // GET /garagen/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_SHOW, produces = MediaType.TEXT_HTML_VALUE)
    public String show(@PathVariable Long id, Model model) {
        System.out.println(">> GARAGE SHOW aufgerufen für Garage-ID: " + id);
        return garageService.getGarage(id)
                .map(garage -> {
                    System.out.println(">> GARAGE SHOW: Garage mit ID " + id + " gefunden");
                    model.addAttribute("garage", garage);
                    return "garagen/show";
                })
                .orElseGet(() -> {
                    System.out.println(">> GARAGE SHOW: Garage mit ID " + id + " nicht gefunden, redirect zu /garagen");
                    return "redirect:" + BASE_URL;
                });
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW_CREATE_FORM: Formular „Neue Garage erstellen“ anzeigen
    // GET /garagen/new
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_NEW, produces = MediaType.TEXT_HTML_VALUE)
    public String showCreateForm(Model model) {
        System.out.println(">> GARAGE SHOW_CREATE_FORM aufgerufen: neues Garage‐Formular anzeigen");
        model.addAttribute("newGarage", new CreateGarageForm());
        model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
        return "garagen/create";
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // HANDLE_CREATE_FORM: Neue Garage speichern
    // POST /garagen
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(
            value    = ROUTE_CREATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE
    )
    public String handleCreateForm(
            @Valid @ModelAttribute("newGarage") CreateGarageForm form,
            BindingResult result,
            Model model
    ) {
        System.out.println(">> GARAGE HANDLE_CREATE_FORM aufgerufen: verarbeite neue Garage");
        System.out.println(">> GARAGE HANDLE_CREATE_FORM: apiKey = '" + apiKey + "'");

        if (result.hasErrors()) {
            System.out.println(">> GARAGE HANDLE_CREATE_FORM: Validierungsfehler, zeige Create‐Form erneut");
            model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
            return "garagen/create";
        }

        Adresse adresse = new Adresse(
                form.getOrt(),
                form.getPlz(),
                form.getStrasse(),
                form.getHausnummer()
        );
        System.out.println(">> GARAGE HANDLE_CREATE_FORM: Adresse erstellt: " +
                form.getOrt() + ", " + form.getPlz() + ", " + form.getStrasse() + " " + form.getHausnummer());

        var createCmd = new GarageCreateCommand(
                form.getBezeichnung(),
                form.getPlaetze(),
                adresse,
                form.getAufsichtId()
        );
        System.out.println(">> GARAGE HANDLE_CREATE_FORM: GarageCreateCommand erstellt. Bezeichnung=" + form.getBezeichnung());

        System.out.println(">> GARAGE HANDLE_CREATE_FORM: Rufe GarageService.createGarage auf");
        garageService.createGarage(apiKey, createCmd);
        System.out.println(">> GARAGE HANDLE_CREATE_FORM: createGarage beendet, leite weiter zu /garagen");

        return "redirect:" + BASE_URL;
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW_EDIT_FORM: Formular „Garage bearbeiten“ anzeigen
    // GET /garagen/{id}/edit
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_EDIT, produces = MediaType.TEXT_HTML_VALUE)
    public String showEditForm(@PathVariable Long id, Model model) {
        System.out.println(">> GARAGE SHOW_EDIT_FORM aufgerufen für Garage-ID: " + id);
        return garageService.getGarage(id)
                .map(garage -> {
                    System.out.println(">> GARAGE SHOW_EDIT_FORM: Garage gefunden, fülle UpdateGarageForm");
                    UpdateGarageForm form = new UpdateGarageForm();
                    form.setId(garage.getId().id());
                    form.setAufsichtId(
                            garage.getAufsicht() != null
                                    ? garage.getAufsicht().getId().id()
                                    : null
                    );
                    model.addAttribute("editGarage", form);
                    model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
                    return "garagen/edit";
                })
                .orElseGet(() -> {
                    System.out.println(">> GARAGE SHOW_EDIT_FORM: Garage nicht gefunden, redirect zu /garagen");
                    return "redirect:" + BASE_URL;
                });
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // HANDLE_UPDATE_FORM: Garage‐Daten speichern
    // POST /garagen/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(
            value    = ROUTE_UPDATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE
    )
    public String handleUpdateForm(
            @PathVariable Long id,
            @Valid @ModelAttribute("editGarage") UpdateGarageForm form,
            BindingResult result,
            Model model
    ) {
        System.out.println(">> GARAGE HANDLE_UPDATE_FORM aufgerufen für Garage-ID: " + id);
        System.out.println(">> GARAGE HANDLE_UPDATE_FORM: apiKey = '" + apiKey + "'");

        if (result.hasErrors()) {
            System.out.println(">> GARAGE HANDLE_UPDATE_FORM: Validierungsfehler, zeige Edit‐Form erneut");
            model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
            return "garagen/edit";
        }

        var updateCmd = new GarageUpdateAufsichtCommand(
                id,
                form.getAufsichtId()
        );
        System.out.println(">> GARAGE HANDLE_UPDATE_FORM: GarageUpdateAufsichtCommand erstellt mit AufsichtId=" + form.getAufsichtId());
        System.out.println(">> GARAGE HANDLE_UPDATE_FORM: Rufe GarageService.updateGaragemitarbeiter auf");
        garageService.updateGaragemitarbeiter(apiKey, updateCmd);
        System.out.println(">> GARAGE HANDLE_UPDATE_FORM: updateGaragemitarbeiter beendet, leite weiter zu /garagen/" + id);

        return "redirect:" + BASE_URL + "/" + id;
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // DELETE per einfachem POST (kein HiddenHttpMethodFilter nötig)
    // POST /garagen/delete/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(value = "/delete/{id}", produces = MediaType.TEXT_HTML_VALUE)
    public String deleteGarageViaPost(@PathVariable Long id) {
        System.out.println(">> GARAGE DELETE_GARAGE_VIA_POST aufgerufen für Garage-ID: " + id);
        garageService.deleteGarage(apiKey, id);
        System.out.println(">> GARAGE DELETE_GARAGE_VIA_POST: deleteGarage beendet, leite weiter zu /garagen");
        return "redirect:" + BASE_URL;
    }
}
