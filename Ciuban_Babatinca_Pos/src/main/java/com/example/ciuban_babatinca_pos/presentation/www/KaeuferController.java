package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferCreateCommand;
import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferUpdateAdresseCommand;
import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.presentation.www.forms.CreateKaeuferForm;
import com.example.ciuban_babatinca_pos.presentation.www.forms.UpdateKaeuferForm;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(KaeuferController.BASE_URL)
@RequiredArgsConstructor
public class KaeuferController implements RedirectForwardSupport {

    private final KaeuferService kaeuferService;

    /**
     * Liest den API-Key beim Start aus application.properties:
     *   app.api-key=HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67
     */
    @Value("${app.api-key}")
    private String apiKey;

    public static final String BASE_URL     = "/kaeufer";
    public static final String ROUTE_INDEX  = "";         // GET  /kaeufer
    public static final String ROUTE_SHOW   = "/{id}";    // GET  /kaeufer/{id}
    public static final String ROUTE_NEW    = "/new";     // GET  /kaeufer/new
    public static final String ROUTE_CREATE = "";         // POST /kaeufer
    public static final String ROUTE_EDIT   = "/{id}/edit";  // GET  /kaeufer/{id}/edit
    public static final String ROUTE_UPDATE = "/{id}";       // POST /kaeufer/{id}
    public static final String ROUTE_DELETE = "/delete/{id}"; // POST /kaeufer/delete/{id}

    // ──────────────────────────────────────────────────────────────────────────────
    // INDEX: Liste aller Käufer (HTML)
    // GET /kaeufer
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_INDEX, produces = MediaType.TEXT_HTML_VALUE)
    public String index(Model model) {
        System.out.println(">> KAEUFER INDEX: Liste aller Käufer abrufen");
        var kaeuferList = kaeuferService.getAll();

        // Immer die Liste anzeigen, auch wenn nur ein einziger Käufer existiert:
        model.addAttribute("kaeuferList", kaeuferList);
        return "kaeufer/index";
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW: Einzelner Käufer anzeigen (HTML)
    // GET /kaeufer/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_SHOW, produces = MediaType.TEXT_HTML_VALUE)
    public String show(@PathVariable Long id, Model model) {
        System.out.println(">> KAEUFER SHOW: Antrag für Käufer-ID " + id);
        return kaeuferService.getKaeufer(id)
                .map(k -> {
                    System.out.println(">> KAEUFER SHOW: Käufer gefunden, zeige Detailseite");
                    model.addAttribute("kaeufer", k);
                    return "kaeufer/show";
                })
                .orElseGet(() -> {
                    System.out.println(">> KAEUFER SHOW: Nicht gefunden, zurück zu /kaeufer");
                    return "redirect:" + BASE_URL;
                });
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW_CREATE_FORM: Formular „Neuer Käufer“ anzeigen (HTML)
    // GET /kaeufer/new
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_NEW, produces = MediaType.TEXT_HTML_VALUE)
    public String showCreateForm(Model model) {
        System.out.println(">> KAEUFER SHOW_CREATE_FORM: Neues Käufer-Formular anzeigen");
        model.addAttribute("newKaeufer", new CreateKaeuferForm());
        return "kaeufer/create";
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // HANDLE_CREATE_FORM: Neuer Käufer speichern (HTML-Redirect)
    // POST /kaeufer
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(
            value    = ROUTE_CREATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE
    )
    public String handleCreateForm(
            @Valid @ModelAttribute("newKaeufer") CreateKaeuferForm form,
            BindingResult result,
            Model model
    ) {
        System.out.println(">> KAEUFER HANDLE_CREATE_FORM: Verarbeite neues Käufer-Formular");
        System.out.println(">> KAEUFER HANDLE_CREATE_FORM: apiKey = '" + apiKey + "'");

        if (result.hasErrors()) {
            System.out.println(">> KAEUFER HANDLE_CREATE_FORM: Validierungsfehler, erneut Formular anzeigen");
            return "kaeufer/create";
        }

        Adresse adresse = new Adresse(
                form.getOrt(),
                form.getPlz(),
                form.getStrasse(),
                form.getHausnummer()
        );
        System.out.println(">> KAEUFER HANDLE_CREATE_FORM: Adresse erstellt: " +
                form.getOrt() + ", " + form.getPlz() + ", " + form.getStrasse() + " " + form.getHausnummer());

        KaeuferCreateCommand createCmd = new KaeuferCreateCommand(
                form.getVorname(),
                form.getNachname(),
                form.createTelefonnummer().value(),
                form.createEmail().value(),
                adresse
        );
        System.out.println(">> KAEUFER HANDLE_CREATE_FORM: KaeuferCreateCommand erstellt. Nachname=" + form.getNachname());

        System.out.println(">> KAEUFER HANDLE_CREATE_FORM: Rufe kaeuferService.createKaeufer");
        kaeuferService.createKaeufer(apiKey, createCmd);
        System.out.println(">> KAEUFER HANDLE_CREATE_FORM: createKaeufer beendet, leite weiter zu /kaeufer");

        return "redirect:" + BASE_URL;
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW_EDIT_FORM: Formular „Käufer bearbeiten“ anzeigen (HTML)
    // GET /kaeufer/{id}/edit
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_EDIT, produces = MediaType.TEXT_HTML_VALUE)
    public String showEditForm(
            @PathVariable Long id,
            Model model
    ) {
        System.out.println(">> KAEUFER SHOW_EDIT_FORM: Käufer-Formular bearbeiten für ID " + id);
        return kaeuferService.getKaeufer(id)
                .map(k -> {
                    System.out.println(">> KAEUFER SHOW_EDIT_FORM: Käufer gefunden, fülle UpdateKaeuferForm");
                    UpdateKaeuferForm form = new UpdateKaeuferForm();
                    form.setId(k.getId().id());
                    form.setStrasse(k.getAdresse().strasse());
                    form.setHausnummer(k.getAdresse().hausnr());
                    form.setPlz(k.getAdresse().plz());
                    form.setOrt(k.getAdresse().ort());

                    model.addAttribute("editKaeufer", form);
                    return "kaeufer/edit";
                })
                .orElseGet(() -> {
                    System.out.println(">> KAEUFER SHOW_EDIT_FORM: Nicht gefunden, zurück zu /kaeufer");
                    return "redirect:" + BASE_URL;
                });
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // HANDLE_UPDATE_FORM: Käufer-Daten speichern (HTML-Redirect)
    // POST /kaeufer/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(
            value    = ROUTE_UPDATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE
    )
    public String handleUpdateForm(
            @PathVariable Long id,
            @Valid @ModelAttribute("editKaeufer") UpdateKaeuferForm form,
            BindingResult result,
            Model model
    ) {
        System.out.println(">> KAEUFER HANDLE_UPDATE_FORM: Verarbeite Aktualisierung für Käufer-ID " + id);
        System.out.println(">> KAEUFER HANDLE_UPDATE_FORM: apiKey = '" + apiKey + "'");

        if (result.hasErrors()) {
            System.out.println(">> KAEUFER HANDLE_UPDATE_FORM: Validierungsfehler, erneut Edit-Formular anzeigen");
            return "kaeufer/edit";
        }

        Adresse adresse = new Adresse(
                form.getOrt(),
                form.getPlz(),
                form.getStrasse(),
                form.getHausnummer()
        );
        System.out.println(">> KAEUFER HANDLE_UPDATE_FORM: Neue Adresse erstellt: " +
                form.getOrt() + ", " + form.getPlz() + ", " + form.getStrasse() + " " + form.getHausnummer());

        var updateCmd = new KaeuferUpdateAdresseCommand(
                form.getId(),
                adresse
        );
        System.out.println(">> KAEUFER HANDLE_UPDATE_FORM: KaeuferUpdateAdresseCommand erstellt für ID=" + form.getId());

        System.out.println(">> KAEUFER HANDLE_UPDATE_FORM: Rufe kaeuferService.updateKaeuferAdresse");
        kaeuferService.updateKaeuferAdresse(apiKey, updateCmd);
        System.out.println(">> KAEUFER HANDLE_UPDATE_FORM: updateKaeuferAdresse beendet, leite weiter zu /kaeufer/" + form.getId());

        return "redirect:" + BASE_URL + "/" + form.getId();
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // DELETE per einfachem POST (kein HiddenHttpMethodFilter nötig)
    // POST /kaeufer/delete/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(value = "/delete/{id}", produces = MediaType.TEXT_HTML_VALUE)
    public String deleteKaeuferViaPost(@PathVariable Long id) {
        System.out.println(">> KAEUFER DELETE_KAEUFER_VIA_POST: Aufruf für Käufer-ID " + id);
        kaeuferService.deleteKaeufer(apiKey, id);
        System.out.println(">> KAEUFER DELETE_KAEUFER_VIA_POST: deleteKaeufer beendet, leite weiter zu /kaeufer");
        return "redirect:" + BASE_URL;
    }
}
