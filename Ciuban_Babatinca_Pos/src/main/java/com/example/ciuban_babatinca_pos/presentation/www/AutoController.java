package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoCreateCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateFarbeCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateVorbesitzerCommand;
import com.example.ciuban_babatinca_pos.domain.Modell;
import com.example.ciuban_babatinca_pos.presentation.www.forms.CreateAutoForm;
import com.example.ciuban_babatinca_pos.presentation.www.forms.UpdateAutoForm;
import com.example.ciuban_babatinca_pos.service.AutoService;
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
@RequestMapping(AutoController.BASE_URL)
@RequiredArgsConstructor
public class AutoController implements RedirectForwardSupport {

    private final AutoService autoService;
    private final KaeuferService kaeuferService;

    /**
     * Liest den API-Key beim Start aus application.properties:
     *   app.api-key=HyjXVzs8WeESgU5RYnmk5n9qxLTstMSuXUKqB5eKjB67
     */
    @Value("${app.api-key}")
    private String apiKey;

    public static final String BASE_URL     = "/autos";
    public static final String ROUTE_INDEX  = "";       // GET  /autos
    public static final String ROUTE_SHOW   = "/{id}";  // GET  /autos/{id}
    public static final String ROUTE_NEW    = "/new";   // GET  /autos/new
    public static final String ROUTE_CREATE = "";       // POST /autos
    public static final String ROUTE_EDIT   = "/{id}/edit";   // GET  /autos/{id}/edit
    public static final String ROUTE_UPDATE = "/{id}";        // POST /autos/{id}
    public static final String ROUTE_DELETE = "/delete/{id}"; // DELETE /autos/delete/{id}

    // ──────────────────────────────────────────────────────────────────────────────
    // INDEX: Liste aller Autos
    // GET /autos
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_INDEX, produces = MediaType.TEXT_HTML_VALUE)
    public String index(Model model) {
        System.out.println(">> INDEX aufgerufen: liste aller Autos abrufen");
        var autos = autoService.getAll();

        // Immer die Liste anzeigen, auch wenn nur ein einziges Auto da ist:
        model.addAttribute("autos", autos);
        return "autos/index";
    }


    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW: Einzelnes Auto anzeigen
    // GET /autos/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_SHOW, produces = MediaType.TEXT_HTML_VALUE)
    public String show(@PathVariable Long id, Model model) {
        System.out.println(">> SHOW aufgerufen für Auto-ID: " + id);
        return autoService.getAuto(id)
                .map(auto -> {
                    System.out.println(">> SHOW: Auto mit ID " + id + " gefunden");
                    model.addAttribute("auto", auto);
                    return "autos/show";
                })
                .orElseGet(() -> {
                    System.out.println(">> SHOW: Auto mit ID " + id + " nicht gefunden, redirect zu /autos");
                    return "redirect:" + BASE_URL;
                });
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW_CREATE_FORM: Formular „Neues Auto erstellen“ anzeigen
    // GET /autos/new
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_NEW, produces = MediaType.TEXT_HTML_VALUE)
    public String showCreateForm(Model model) {
        System.out.println(">> SHOW_CREATE_FORM aufgerufen: neues Auto-Formular anzeigen");
        model.addAttribute("newAuto", new CreateAutoForm());
        model.addAttribute("getriebeList", com.example.ciuban_babatinca_pos.domain.Getriebe.values());
        model.addAttribute("karosserieList", com.example.ciuban_babatinca_pos.domain.Karosserie.values());
        model.addAttribute("existingPersons", kaeuferService.getAll());
        return "autos/create";
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // HANDLE_CREATE_FORM: Neues Auto speichern
    // POST /autos
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(
            value    = ROUTE_CREATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE
    )
    public String handleCreateForm(
            @Valid @ModelAttribute("newAuto") CreateAutoForm form,
            BindingResult result,
            Model model
    ) {
        System.out.println(">> HANDLE_CREATE_FORM aufgerufen: verarbeite neues Auto");
        System.out.println(">> HANDLE_CREATE_FORM: apiKey = '" + apiKey + "'");

        if (result.hasErrors()) {
            System.out.println(">> HANDLE_CREATE_FORM: Validierungsfehler, zeige Create-Form erneut");
            model.addAttribute("getriebeList", com.example.ciuban_babatinca_pos.domain.Getriebe.values());
            model.addAttribute("karosserieList", com.example.ciuban_babatinca_pos.domain.Karosserie.values());
            model.addAttribute("existingPersons", kaeuferService.getAll());
            return "autos/create";
        }

        System.out.println(">> HANDLE_CREATE_FORM: Formular validiert, erstelle Modell-Objekt");
        Modell modell = new Modell(
                form.getMarke(),
                form.getModell(),
                form.getLeistung(),
                form.getSitze(),
                form.getKarosserie(),
                form.getGetriebe()
        );
        System.out.println(">> HANDLE_CREATE_FORM: Modell erstellt: " + modell.marke() + " " + modell.modell());

        AutoCreateCommand createCmd = new AutoCreateCommand(
                form.getKennzeichen(),
                form.getFarbe(),
                form.getVorbesitzer(),
                modell,
                form.getBesitzerId()
        );
        System.out.println(">> HANDLE_CREATE_FORM: AutoCreateCommand erstellt. Kennzeichen=" + form.getKennzeichen());

        System.out.println(">> HANDLE_CREATE_FORM: Rufe AutoService.createAuto auf");
        autoService.createAuto(apiKey, createCmd);
        System.out.println(">> HANDLE_CREATE_FORM: createAuto beendet, leite weiter zu /autos");

        return "redirect:" + BASE_URL;
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // SHOW_EDIT_FORM: Formular „Auto bearbeiten“ anzeigen
    // GET /autos/{id}/edit
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping(value = ROUTE_EDIT, produces = MediaType.TEXT_HTML_VALUE)
    public String showEditForm(@PathVariable Long id, Model model) {
        System.out.println(">> SHOW_EDIT_FORM aufgerufen für Auto-ID: " + id);
        return autoService.getAuto(id)
                .map(auto -> {
                    System.out.println(">> SHOW_EDIT_FORM: Auto gefunden, fülle UpdateAutoForm");
                    UpdateAutoForm form = new UpdateAutoForm();
                    form.setId(auto.getAutoId().id());
                    form.setFarbe(auto.getFarbe());
                    form.setVorbesitzer(auto.getVorbesitzer());
                    model.addAttribute("editAuto", form);
                    return "autos/edit";
                })
                .orElseGet(() -> {
                    System.out.println(">> SHOW_EDIT_FORM: Auto nicht gefunden, redirect zu /autos");
                    return "redirect:" + BASE_URL;
                });
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // HANDLE_UPDATE_FORM: Auto-Daten speichern
    // POST /autos/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(
            value    = ROUTE_UPDATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE
    )
    public String handleUpdateForm(
            @PathVariable Long id,
            @Valid @ModelAttribute("editAuto") UpdateAutoForm form,
            BindingResult result,
            Model model
    ) {
        System.out.println(">> HANDLE_UPDATE_FORM aufgerufen für Auto-ID: " + id);
        System.out.println(">> HANDLE_UPDATE_FORM: apiKey = '" + apiKey + "'");

        if (result.hasErrors()) {
            System.out.println(">> HANDLE_UPDATE_FORM: Validierungsfehler, zeige Edit-Form erneut");
            return "autos/edit";
        }

        System.out.println(">> HANDLE_UPDATE_FORM: Erzeuge AutoUpdateFarbeCommand");
        var farbeCmd = new AutoUpdateFarbeCommand(id, form.getFarbe());
        System.out.println(">> HANDLE_UPDATE_FORM: Rufe AutoService.updateAutoFarbe auf");
        autoService.updateAutoFarbe(apiKey, farbeCmd);
        System.out.println(">> HANDLE_UPDATE_FORM: updateAutoFarbe beendet");

        System.out.println(">> HANDLE_UPDATE_FORM: Erzeuge AutoUpdateVorbesitzerCommand");
        var vorbesitzerCmd = new AutoUpdateVorbesitzerCommand(id, form.getVorbesitzer());
        System.out.println(">> HANDLE_UPDATE_FORM: Rufe AutoService.updateAutoVorbesitzer auf");
        autoService.updateAutoVorbesitzer(apiKey, vorbesitzerCmd);
        System.out.println(">> HANDLE_UPDATE_FORM: updateAutoVorbesitzer beendet");

        System.out.println(">> HANDLE_UPDATE_FORM: Erfolgreich, leite weiter zu /autos/" + id);
        return "redirect:" + BASE_URL + "/" + id;
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // DELETE: Auto löschen
    // DELETE /autos/delete/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping(value = "/delete/{id}", produces = MediaType.TEXT_HTML_VALUE)
    public String deleteAutoViaPost(@PathVariable Long id) {
        System.out.println(">> DELETE_AUTO_VIA_POST aufgerufen für Auto-ID: " + id);
        autoService.deleteAuto(apiKey, id);
        System.out.println(">> DELETE_AUTO_VIA_POST: deleteAuto beendet, leite weiter zu /autos");
        return "redirect:" + BASE_URL;
    }
}
