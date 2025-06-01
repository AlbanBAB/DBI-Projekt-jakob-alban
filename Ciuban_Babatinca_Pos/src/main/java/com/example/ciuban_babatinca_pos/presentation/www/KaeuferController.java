package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferCreateCommand;
import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferUpdateAdresseCommand;
import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.presentation.www.forms.CreateKaeuferForm;
import com.example.ciuban_babatinca_pos.presentation.www.forms.UpdateKaeuferForm;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

    public static final String BASE_URL     = "/kaeufer";
    public static final String ROUTE_INDEX  = "";
    public static final String ROUTE_SHOW   = "/{id}";
    public static final String ROUTE_NEW    = "/new";
    public static final String ROUTE_CREATE = ROUTE_NEW;
    public static final String ROUTE_EDIT   = "/{id}/edit";
    public static final String ROUTE_UPDATE = "/{id}";
    public static final String ROUTE_DELETE = "/delete/{id}";

    /**
     * LISTE aller Käufer (HTML)
     * GET /kaeufer
     */
    @GetMapping(value = ROUTE_INDEX, produces = MediaType.TEXT_HTML_VALUE)
    public String index(Model model) {
        var kaeuferList = kaeuferService.getAll();
        if (kaeuferList.size() == 1) {
            model.addAttribute("kaeufer", kaeuferList.get(0));
            return "kaeufer/show";
        } else {
            model.addAttribute("kaeuferList", kaeuferList);
            return "kaeufer/index";
        }
    }

    /**
     * DETAIL-Ansicht eines Käufers (HTML)
     * GET /kaeufer/{id}
     */
    @GetMapping(value = ROUTE_SHOW, produces = MediaType.TEXT_HTML_VALUE)
    public String show(@PathVariable Long id, Model model) {
        return kaeuferService.getKaeufer(id)
                .map(k -> {
                    model.addAttribute("kaeufer", k);
                    return "kaeufer/show";
                })
                .orElse("kaeufer/index");
    }

    /**
     * Formular-Anzeige: Neuer Käufer erstellen (HTML)
     * GET /kaeufer/new
     */
    @GetMapping(value = ROUTE_NEW, produces = MediaType.TEXT_HTML_VALUE)
    public String showCreateForm(Model model) {
        model.addAttribute("newKaeufer", new CreateKaeuferForm());
        return "kaeufer/create";
    }

    /**
     * Formular-Verarbeitung: Neuer Käufer speichern (HTML-Redirect)
     * POST /kaeufer/new
     */
    @PostMapping(value = ROUTE_CREATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE)
    public String handleCreateForm(
            @Valid @ModelAttribute("newKaeufer") CreateKaeuferForm form,
            BindingResult result,
            Model model,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        if (result.hasErrors()) {
            return "kaeufer/create";
        }

        Adresse adresse = new Adresse(
                form.getOrt(),
                form.getPlz(),
                form.getStrasse(),
                form.getHausnummer()
        );
        KaeuferCreateCommand createCmd = new KaeuferCreateCommand(
                form.getVorname(),
                form.getNachname(),
                form.createTelefonnummer().value(),
                form.createEmail().value(),
                adresse
        );
        kaeuferService.createKaeufer(apiKey, createCmd);

        return "redirect:" + BASE_URL;
    }

    /**
     * Formular-Anzeige: Käufer bearbeiten (HTML)
     * GET /kaeufer/{id}/edit
     */
    @GetMapping(value = ROUTE_EDIT, produces = MediaType.TEXT_HTML_VALUE)
    public String showEditForm(
            @PathVariable Long id,
            Model model
    ) {
        return kaeuferService.getKaeufer(id)
                .map(k -> {
                    UpdateKaeuferForm form = new UpdateKaeuferForm();
                    // k.getId().id() liefert den echten Long-Wert
                    form.setId(k.getId().id());
                    form.setStrasse(k.getAdresse().strasse());
                    form.setHausnummer(k.getAdresse().hausnr());
                    form.setPlz(k.getAdresse().plz());
                    form.setOrt(k.getAdresse().ort());

                    model.addAttribute("editKaeufer", form);
                    return "kaeufer/edit";
                })
                .orElse("redirect:" + BASE_URL);
    }

    /**
     * Formular-Verarbeitung: Käufer aktualisieren (HTML-Redirect)
     * POST /kaeufer/{id}
     */
    @PostMapping(value = ROUTE_UPDATE,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_HTML_VALUE)
    public String handleUpdateForm(
            @PathVariable Long id,
            @Valid @ModelAttribute("editKaeufer") UpdateKaeuferForm form,
            BindingResult result,
            Model model,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        if (result.hasErrors()) {
            return "kaeufer/edit";
        }

        Adresse adresse = new Adresse(
                form.getOrt(),
                form.getPlz(),
                form.getStrasse(),
                form.getHausnummer()
        );
        var updateCmd = new KaeuferUpdateAdresseCommand(
                form.getId(),
                adresse
        );
        kaeuferService.updateKaeuferAdresse(apiKey, updateCmd);

        return "redirect:" + BASE_URL + "/" + form.getId();
    }

    /**
     * Käufer löschen (HTML-Redirect)
     * DELETE /kaeufer/{id}
     */
    @DeleteMapping(value = ROUTE_DELETE, produces = MediaType.TEXT_HTML_VALUE)
    public String deleteKaeufer(
            @PathVariable Long id,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        kaeuferService.deleteKaeufer(apiKey, id);
        return "redirect:" + BASE_URL;
    }
}
