// File: src/main/java/com/example/ciuban_babatinca_pos/presentation/www/VertragController.java
package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragCreateCommand;
import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragUpdateAutoCommand;
import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragUpdateKaeuferCommand;
import com.example.ciuban_babatinca_pos.presentation.www.forms.CreateVertragForm;
import com.example.ciuban_babatinca_pos.presentation.www.forms.UpdateVertragForm;
import com.example.ciuban_babatinca_pos.service.AutoService;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import com.example.ciuban_babatinca_pos.service.VertragService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

    public static final String BASE_URL      = "/vertraege";
    public static final String ROUTE_INDEX   = "";
    public static final String ROUTE_SHOW    = "/{id}";
    public static final String ROUTE_NEW     = "/new";
    public static final String ROUTE_CREATE  = ROUTE_NEW;
    public static final String ROUTE_EDIT    = "/{id}/edit";
    public static final String ROUTE_UPDATE  = "/{id}";
    public static final String ROUTE_DELETE  = "/delete/{id}";

    @GetMapping(ROUTE_INDEX)
    public String index(Model model) {
        var vertragList = vertragService.getAll();
        if (vertragList.size() == 1) {
            model.addAttribute("vertrag", vertragList.get(0));
            return "vertraege/show";
        } else {
            model.addAttribute("vertraege", vertragList);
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
        model.addAttribute("kaeuferList", kaeuferService.getAll());
        model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
        return "vertraege/create";
    }

    @PostMapping(ROUTE_CREATE)
    public String handleCreateForm(
            @Valid @ModelAttribute("newVertrag") CreateVertragForm form,
            BindingResult result,
            Model model,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        if (result.hasErrors()) {
            model.addAttribute("autos", autoService.getAll());
            model.addAttribute("kaeuferList", kaeuferService.getAll());
            model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
            return "vertraege/create";
        }

        var createCmd = new VertragCreateCommand(
                form.getAutoId(),
                form.getKaeuferId(),
                form.getVerkaeuferId()
        );
        vertragService.createVertrag(apiKey, createCmd);

        return "redirect:" + BASE_URL;
    }

    @GetMapping(ROUTE_EDIT)
    public String showEditForm(
            @PathVariable Long id,
            Model model
    ) {
        return vertragService.getVertrag(id)
                .map(v -> {
                    UpdateVertragForm form = new UpdateVertragForm();
                    form.setId(v.getId().id());
                    form.setAutoId(v.getAuto().getAutoId().id());
                    form.setKaeuferId(v.getKaeufer().getId().id());

                    model.addAttribute("editVertrag", form);
                    model.addAttribute("autos", autoService.getAll());
                    model.addAttribute("kaeuferList", kaeuferService.getAll());
                    model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
                    return "vertraege/edit";
                })
                .orElse("redirect:" + BASE_URL);
    }

    @PostMapping(ROUTE_UPDATE)
    public String handleUpdateForm(
            @PathVariable Long id,
            @Valid @ModelAttribute("editVertrag") UpdateVertragForm form,
            BindingResult result,
            Model model,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        if (result.hasErrors()) {
            model.addAttribute("autos", autoService.getAll());
            model.addAttribute("kaeuferList", kaeuferService.getAll());
            model.addAttribute("mitarbeiterList", mitarbeiterService.getAll());
            return "vertraege/edit";
        }

        // Update Auto
        var autoCmd = new VertragUpdateAutoCommand(
                form.getId(),
                form.getAutoId()
        );
        vertragService.updateVertragAuto(apiKey, autoCmd);

        // Update Kaeufer
        var kaeuferCmd = new VertragUpdateKaeuferCommand(
                form.getId(),
                form.getKaeuferId()
        );
        vertragService.updateVertragKaeufer(apiKey, kaeuferCmd);

        return "redirect:" + BASE_URL + "/" + form.getId();
    }

    @DeleteMapping(ROUTE_DELETE)
    public String deleteVertrag(
            @PathVariable Long id,
            @RequestHeader("X-API-KEY") String apiKey
    ) {
        vertragService.deleteVertrag(apiKey, id);
        return "redirect:" + BASE_URL;
    }
}
