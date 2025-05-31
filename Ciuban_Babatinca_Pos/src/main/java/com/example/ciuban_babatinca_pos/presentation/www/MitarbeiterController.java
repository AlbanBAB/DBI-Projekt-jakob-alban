package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterCreateCommand;
import com.example.ciuban_babatinca_pos.domain.MitarbeiterTyp;
import com.example.ciuban_babatinca_pos.presentation.www.forms.CreateMitarbeiterForm;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(MitarbeiterController.BASE_URL)
@RequiredArgsConstructor
public class MitarbeiterController implements RedirectForwardSupport {

    private final MitarbeiterService mitarbeiterService;

    @Value("${api.key}")
    private String apiKey;

    public static final String BASE_URL = "/mitarbeiter";
    public static final String ROUTE_INDEX = "";
    public static final String ROUTE_SHOW = "/{id}";
    public static final String ROUTE_NEW = "/new";
    public static final String ROUTE_CREATE = ROUTE_NEW;
    public static final String ROUTE_DELETE = "/delete/{id}";

    @GetMapping(ROUTE_INDEX)
    public String index(Model model) {
        var mitarbeiter = mitarbeiterService.getAll();
        if (mitarbeiter.size() == 1) {
            model.addAttribute("mitarbeiter", mitarbeiter.get(0));
            return "mitarbeiter/show";
        } else {
            model.addAttribute("mitarbeiter", mitarbeiter);
            return "mitarbeiter/index";
        }
    }

    @GetMapping(ROUTE_SHOW)
    public String show(@PathVariable Long id, Model model) {
        return mitarbeiterService.getMitarbeiter(id)
                .map(m -> {
                    model.addAttribute("mitarbeiter", m);
                    return "mitarbeiter/show";
                })
                .orElse("mitarbeiter/index");
    }

    @GetMapping(ROUTE_NEW)
    public String showCreateForm(Model model) {
        model.addAttribute("newMitarbeiter", new CreateMitarbeiterForm());
        model.addAttribute("mitarbeiterTypen", MitarbeiterTyp.values());
        return "mitarbeiter/create";
    }

    @PostMapping(ROUTE_CREATE)
    public String handleCreateForm(@Valid @ModelAttribute("newMitarbeiter") CreateMitarbeiterForm form,
                                   BindingResult result,
                                   Model model) {
        if (result.hasErrors()) {
            model.addAttribute("mitarbeiterTypen", MitarbeiterTyp.values());
            return "mitarbeiter/create";
        }

        MitarbeiterCreateCommand command = new MitarbeiterCreateCommand(
                form.getVorname(),
                form.getNachname(),
                form.getTelefonnummer(),
                form.getEmail(),
                form.getTyp()
        );

        mitarbeiterService.createMitarbeiter(apiKey, command);

        return "redirect:" + BASE_URL;
    }

    @GetMapping(ROUTE_DELETE)
    public String deleteMitarbeiter(@PathVariable Long id) {
        mitarbeiterService.deleteMitarbeiter(apiKey, id);
        return "redirect:" + BASE_URL;
    }
}
