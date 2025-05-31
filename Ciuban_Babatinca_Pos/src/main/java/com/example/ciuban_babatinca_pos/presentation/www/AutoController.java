// File: src/main/java/com/example/ciuban_babatinca_pos/presentation/www/AutoController.java
package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoCreateCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateFarbeCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateVorbesitzerCommand;
import com.example.ciuban_babatinca_pos.domain.Modell;
import com.example.ciuban_babatinca_pos.presentation.www.forms.CreateAutoForm;
import com.example.ciuban_babatinca_pos.presentation.www.forms.UpdateAutoForm;
import com.example.ciuban_babatinca_pos.service.AutoService;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
import com.example.ciuban_babatinca_pos.service.PersonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(AutoController.BASE_URL)
@RequiredArgsConstructor
public class AutoController implements RedirectForwardSupport {

    private final AutoService autoService;
    private final PersonService personService;

    public static final String BASE_URL     = "/autos";
    public static final String ROUTE_INDEX  = "";
    public static final String ROUTE_SHOW   = "/{id}";
    public static final String ROUTE_NEW    = "/new";
    public static final String ROUTE_CREATE = ROUTE_NEW;
    public static final String ROUTE_EDIT   = "/{id}/edit";
    public static final String ROUTE_UPDATE = "/{id}";
    public static final String ROUTE_DELETE = "/delete/{id}";
    private final KaeuferService kaeuferService;

    @GetMapping(ROUTE_INDEX)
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

    @GetMapping(ROUTE_SHOW)
    public String show(@PathVariable Long id, Model model) {
        return autoService.getAuto(id)
                .map(auto -> {
                    model.addAttribute("auto", auto);
                    return "autos/show";
                })
                .orElse("autos/index");
    }

    @GetMapping(ROUTE_NEW)
    public String showCreateForm(Model model) {
        // Form‐Backing‐Object
        model.addAttribute("newAuto", new CreateAutoForm());

        // Liste aller Getriebe‐Enum‐Werte ins Model packen
        model.addAttribute("getriebeList", com.example.ciuban_babatinca_pos.domain.Getriebe.values());

        // Falls du Karosserie auch per Dropdown hättest:
        model.addAttribute("karosserieList", com.example.ciuban_babatinca_pos.domain.Karosserie.values());

        // Und die vorhandenen Käufer (Personen)
        model.addAttribute("existingPersons", kaeuferService.getAll());
        return "autos/create";
    }

    @PostMapping(ROUTE_CREATE)
    public String handleCreateForm(
            @Valid @ModelAttribute("newAuto") CreateAutoForm form,
            BindingResult result,
            Model model,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        if (result.hasErrors()) {
            model.addAttribute("existingPersons", personService.getAll());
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

    @GetMapping(ROUTE_EDIT)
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

    @PostMapping(ROUTE_UPDATE)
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

    @DeleteMapping(ROUTE_DELETE)
    public String deleteAuto(
            @PathVariable Long id,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        autoService.deleteAuto(apiKey, id);
        return "redirect:" + BASE_URL;
    }
}
