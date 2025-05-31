package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageCreateCommand;
import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.presentation.www.forms.CreateGarageForm;
import com.example.ciuban_babatinca_pos.service.GarageService;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${api.key}")
    private String apiKey;

    public static final String BASE_URL = "/garagen";
    public static final String ROUTE_INDEX = "";
    public static final String ROUTE_SHOW = "/{id}";
    public static final String ROUTE_NEW = "/new";
    public static final String ROUTE_CREATE = ROUTE_NEW;
    public static final String ROUTE_DELETE = "/delete/{id}";

    @GetMapping(ROUTE_INDEX)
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

    @GetMapping(ROUTE_SHOW)
    public String show(@PathVariable Long id, Model model) {
        return garageService.getGarage(id)
                .map(g -> {
                    model.addAttribute("garage", g);
                    return "garagen/show";
                })
                .orElse("garagen/index");
    }

    @GetMapping(ROUTE_NEW)
    public String showCreateForm(Model model) {
        model.addAttribute("newGarage", new CreateGarageForm());
        model.addAttribute("mitarbeiter", mitarbeiterService.getAll());
        return "garagen/create";
    }

    @PostMapping(ROUTE_CREATE)
    public String handleCreateForm(@Valid @ModelAttribute("newGarage") CreateGarageForm form,
                                   BindingResult result,
                                   Model model) {
        if (result.hasErrors()) {
            model.addAttribute("mitarbeiter", mitarbeiterService.getAll());
            return "garagen/create";
        }

        Adresse adresse = new Adresse(form.getStrasse(), form.getHausnummer(), form.getPlz(), form.getOrt());
        GarageCreateCommand command = new GarageCreateCommand(
                form.getBezeichnung(),
                form.getPlaetze(),
                adresse,
                form.getAufsichtId()
        );

        garageService.createGarage(apiKey, command);

        return "redirect:" + BASE_URL;
    }

    @GetMapping(ROUTE_DELETE)
    public String deleteGarage(@PathVariable Long id) {
        garageService.deleteGarage(apiKey, id);
        return "redirect:" + BASE_URL;
    }
}