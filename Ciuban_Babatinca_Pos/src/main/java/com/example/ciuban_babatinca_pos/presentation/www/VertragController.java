package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragCreateCommand;
import com.example.ciuban_babatinca_pos.presentation.www.forms.CreateVertragForm;
import com.example.ciuban_babatinca_pos.service.VertragService;
import com.example.ciuban_babatinca_pos.service.AutoService;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${api.key}")
    private String apiKey;

    public static final String BASE_URL = "/vertraege";
    public static final String ROUTE_INDEX = "";
    public static final String ROUTE_SHOW = "/{id}";
    public static final String ROUTE_NEW = "/new";
    public static final String ROUTE_CREATE = ROUTE_NEW;
    public static final String ROUTE_DELETE = "/delete/{id}";

    @GetMapping(ROUTE_INDEX)
    public String index(Model model) {
        var vertraege = vertragService.getAll();
        if (vertraege.size() == 1) {
            model.addAttribute("vertrag", vertraege.get(0));
            return "vertraege/show";
        } else {
            model.addAttribute("vertraege", vertraege);
            return "vertraege/index";
        }
    }

    @GetMapping(ROUTE_SHOW)
    public String show(@PathVariable Long id, Model model) {
        return vertragService.getVertrag(id)
                .map(v -> {
                    model.addAttribute("vertrag", v);
                    return "vertraege/show";
                })
                .orElse("vertraege/index");
    }

    @GetMapping(ROUTE_NEW)
    public String showCreateForm(Model model) {
        model.addAttribute("newVertrag", new CreateVertragForm());
        model.addAttribute("autos", autoService.getAll());
        model.addAttribute("kaeufer", kaeuferService.getAll());
        model.addAttribute("mitarbeiter", mitarbeiterService.getAll());
        return "vertraege/create";
    }

    @PostMapping(ROUTE_CREATE)
    public String handleCreateForm(@Valid @ModelAttribute("newVertrag") CreateVertragForm form,
                                   BindingResult result,
                                   Model model) {
        if (result.hasErrors()) {
            model.addAttribute("autos", autoService.getAll());
            model.addAttribute("kaeufer", kaeuferService.getAll());
            model.addAttribute("mitarbeiter", mitarbeiterService.getAll());
            return "vertraege/create";
        }

        VertragCreateCommand command = new VertragCreateCommand(
                form.getAutoId(),
                form.getKaeuferId(),
                form.getVerkaeuferId()
        );

        vertragService.createVertrag(apiKey, command);

        return "redirect:" + BASE_URL;
    }

    @GetMapping(ROUTE_DELETE)
    public String deleteVertrag(@PathVariable Long id) {
        vertragService.deleteVertrag(apiKey, id);
        return "redirect:" + BASE_URL;
    }
}