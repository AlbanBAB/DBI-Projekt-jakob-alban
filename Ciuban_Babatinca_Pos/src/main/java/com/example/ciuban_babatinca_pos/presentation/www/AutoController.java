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

    public static final String BASE_URL     = "/autos";
    public static final String ROUTE_INDEX  = "";
    public static final String ROUTE_SHOW   = "/{id}";
    public static final String ROUTE_NEW    = "/new";
    public static final String ROUTE_CREATE = ROUTE_NEW;
    public static final String ROUTE_EDIT   = "/{id}/edit";
    public static final String ROUTE_UPDATE = "/{id}";
    public static final String ROUTE_DELETE = "/delete/{id}";

    /**
     * LISTE aller Autos (als HTML-Seite), wenn der Client text/html erwartet.
     * JSON-Clients (Accept: application/json) werden an den AutoRestController weitergeleitet.
     */
    @GetMapping(value = ROUTE_INDEX, produces = MediaType.TEXT_HTML_VALUE)
    public String index(Model model) {
        var autos = autoService.getAll();
        if (autos.size() == 1) {
            model.addAttribute("auto", autos.get(0));
            return "autos/show";
        } else {
            model.addAttribute("autos", autos);
            return "autos/index";
        }
    }

    /**
     * DETAIL-Ansicht eines einzelnen Autos (HTML).
     */
    @GetMapping(value = ROUTE_SHOW, produces = MediaType.TEXT_HTML_VALUE)
    public String show(@PathVariable Long id, Model model) {
        return autoService.getAuto(id)
                .map(auto -> {
                    model.addAttribute("auto", auto);
                    return "autos/show";
                })
                .orElse("redirect:" + BASE_URL);
    }

    /**
     * Formular-Anzeige: „Neues Auto erstellen“ (HTML).
     */
    @GetMapping(value = ROUTE_NEW, produces = MediaType.TEXT_HTML_VALUE)
    public String showCreateForm(Model model) {
        model.addAttribute("newAuto", new CreateAutoForm());
        model.addAttribute("getriebeList", com.example.ciuban_babatinca_pos.domain.Getriebe.values());
        model.addAttribute("karosserieList", com.example.ciuban_babatinca_pos.domain.Karosserie.values());
        model.addAttribute("existingPersons", kaeuferService.getAll());
        return "autos/create";
    }

    /**
     * Formular-Verarbeitung: POST „Neues Auto speichern“ (HTML-Redirect).
     */
    @PostMapping(value = ROUTE_CREATE, consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE, produces = MediaType.TEXT_HTML_VALUE)
    public String handleCreateForm(
            @Valid @ModelAttribute("newAuto") CreateAutoForm form,
            BindingResult result,
            Model model,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        if (result.hasErrors()) {
            model.addAttribute("getriebeList", com.example.ciuban_babatinca_pos.domain.Getriebe.values());
            model.addAttribute("karosserieList", com.example.ciuban_babatinca_pos.domain.Karosserie.values());
            model.addAttribute("existingPersons", kaeuferService.getAll());
            return "autos/create";
        }

        Modell modell = new Modell(
                form.getMarke(),
                form.getModell(),
                form.getLeistung(),
                form.getSitze(),
                form.getKarosserie(),
                form.getGetriebe()
        );

        AutoCreateCommand createCmd = new AutoCreateCommand(
                form.getKennzeichen(),
                form.getFarbe(),
                form.getVorbesitzer(),
                modell,
                form.getBesitzerId()
        );
        autoService.createAuto(apiKey, createCmd);

        return "redirect:" + BASE_URL;
    }

    /**
     * Formular-Anzeige: „Auto bearbeiten“ (HTML).
     */
    @GetMapping(value = ROUTE_EDIT, produces = MediaType.TEXT_HTML_VALUE)
    public String showEditForm(
            @PathVariable Long id,
            Model model
    ) {
        return autoService.getAuto(id)
                .map(auto -> {
                    UpdateAutoForm form = new UpdateAutoForm();
                    form.setId(auto.getAutoId().id());
                    form.setFarbe(auto.getFarbe());
                    form.setVorbesitzer(auto.getVorbesitzer());

                    model.addAttribute("editAuto", form);
                    return "autos/edit";
                })
                .orElse("redirect:" + BASE_URL);
    }

    /**
     * Formular-Verarbeitung: POST „Auto aktualisieren“ (HTML-Redirect).
     * Wir haben hier zwei Teil-Updates (Farbe + Vorbesitzer), die per Commands ablaufen.
     */
    @PostMapping(value = ROUTE_UPDATE, consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE, produces = MediaType.TEXT_HTML_VALUE)
    public String handleUpdateForm(
            @PathVariable Long id,
            @Valid @ModelAttribute("editAuto") UpdateAutoForm form,
            BindingResult result,
            Model model,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        if (result.hasErrors()) {
            return "autos/edit";
        }

        // Update Farbe
        var farbeCmd = new AutoUpdateFarbeCommand(id, form.getFarbe());
        autoService.updateAutoFarbe(apiKey, farbeCmd);

        // Update Vorbesitzer
        var vorbesitzerCmd = new AutoUpdateVorbesitzerCommand(id, form.getVorbesitzer());
        autoService.updateAutoVorbesitzer(apiKey, vorbesitzerCmd);

        return "redirect:" + BASE_URL + "/" + id;
    }

    /**
     * Löschen eines Autos (HTML-Redirect).
     */
    @DeleteMapping(value = ROUTE_DELETE, produces = MediaType.TEXT_HTML_VALUE)
    public String deleteAuto(
            @PathVariable Long id,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        autoService.deleteAuto(apiKey, id);
        return "redirect:" + BASE_URL;
    }
}
