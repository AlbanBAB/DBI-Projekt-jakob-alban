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
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(GarageController.BASE_URL)
@RequiredArgsConstructor
public class GarageController implements RedirectForwardSupport {

    private final GarageService garageService;
    private final MitarbeiterService mitarbeiterService;

    public static final String BASE_URL     = "/garagen";
    public static final String ROUTE_INDEX  = "";
    public static final String ROUTE_SHOW   = "/{id}";
    public static final String ROUTE_NEW    = "/new";
    public static final String ROUTE_CREATE = ROUTE_NEW;
    public static final String ROUTE_EDIT   = "/{id}/edit";
    public static final String ROUTE_UPDATE = "/{id}";
    public static final String ROUTE_DELETE = "/delete/{id}";

    /**
     * LISTE aller Garagen (HTML)
     * GET /garagen
     */
    @GetMapping(value = ROUTE_INDEX, produces = MediaType.TEXT_HTML_VALUE)
    public String index(Model model) {
        var garagen = garageService.getAll();
        if (garagen.size() == 1) {
            model.addAttribute("garage", garagen.get(0));
            return "garagen/show";
        } else {
            model.addAttribute("garagen", garagen);
            return "garagen/index";
        }
    }

    /**
     * DETAIL-Ansicht einer Garage (HTML)
     * GET /garagen/{id}
     */
    @GetMapping(value = ROUTE_SHOW, produces = MediaType.TEXT_HTML_VALUE)
    public String show(@PathVariable Long id, Model model) {
        return garageService.getGarage(id)
                .map(garage -> {
                    model.addAttribute("garage", garage);
                    return "garagen/show";
                })
                .orElse("garagen/index");
    }

    /**
     * Formular-Anzeige: Neue Garage erstellen (HTML)
     * GET /garagen/new
     */
    @GetMapping(value = ROUTE_NEW, produces = MediaType.TEXT_HTML_VALUE)
    public String showCreateForm(Model model) {
        model.addAttribute("newGarage", new CreateGarageForm());
        model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
        return "garagen/create";
    }

    /**
     * Formular-Verarbeitung: Garage speichern (HTML-Redirect)
     * POST /garagen/new
     */
    @PostMapping(value = ROUTE_CREATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE)
    public String handleCreateForm(
            @Valid @ModelAttribute("newGarage") CreateGarageForm form,
            BindingResult result,
            Model model,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        if (result.hasErrors()) {
            model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
            return "garagen/create";
        }

        Adresse adresse = new Adresse(
                form.getStrasse(),
                form.getHausnummer(),
                form.getPlz(),
                form.getOrt()
        );
        var createCmd = new GarageCreateCommand(
                form.getBezeichnung(),
                form.getPlaetze(),
                adresse,
                form.getAufsichtId()
        );
        garageService.createGarage(apiKey, createCmd);

        return "redirect:" + BASE_URL;
    }

    /**
     * Formular-Anzeige: Garage bearbeiten (HTML)
     * GET /garagen/{id}/edit
     */
    @GetMapping(value = ROUTE_EDIT, produces = MediaType.TEXT_HTML_VALUE)
    public String showEditForm(
            @PathVariable Long id,
            Model model
    ) {
        return garageService.getGarage(id)
                .map(garage -> {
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
                .orElse("redirect:" + BASE_URL);
    }

    /**
     * Formular-Verarbeitung: Garage aktualisieren (HTML-Redirect)
     * POST /garagen/{id}
     */
    @PostMapping(value = ROUTE_UPDATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE)
    public String handleUpdateForm(
            @PathVariable Long id,
            @Valid @ModelAttribute("editGarage") UpdateGarageForm form,
            BindingResult result,
            Model model,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        if (result.hasErrors()) {
            model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
            return "garagen/edit";
        }

        var updateCmd = new GarageUpdateAufsichtCommand(
                id,
                form.getAufsichtId()
        );
        garageService.updateGaragemitarbeiter(apiKey, updateCmd);

        return "redirect:" + BASE_URL + "/" + id;
    }

    /**
     * Garage löschen (HTML-Redirect)
     * DELETE /garagen/{id}
     */
    @DeleteMapping(value = ROUTE_DELETE, produces = MediaType.TEXT_HTML_VALUE)
    public String deleteGarage(
            @PathVariable Long id,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        garageService.deleteGarage(apiKey, id);
        return "redirect:" + BASE_URL;
    }
}
