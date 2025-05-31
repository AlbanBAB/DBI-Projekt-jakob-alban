package com.example.ciuban_babatinca_pos.presentation.www;

import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferCreateCommand;
import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.presentation.www.forms.CreateKaeuferForm;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(KaeuferController.BASE_URL)
@RequiredArgsConstructor
public class KaeuferController implements RedirectForwardSupport {

    private final KaeuferService kaeuferService;

    @Value("${api.key}")
    private String apiKey;

    public static final String BASE_URL = "/kaeufer";
    public static final String ROUTE_INDEX = "";
    public static final String ROUTE_SHOW = "/{id}";
    public static final String ROUTE_NEW = "/new";
    public static final String ROUTE_CREATE = ROUTE_NEW;
    public static final String ROUTE_DELETE = "/delete/{id}";

    @GetMapping(ROUTE_INDEX)
    public String index(Model model) {
        var kaeufer = kaeuferService.getAll();
        if (kaeufer.size() == 1) {
            model.addAttribute("kaeufer", kaeufer.get(0));
            return "kaeufer/show";
        } else {
            model.addAttribute("kaeufer", kaeufer);
            return "kaeufer/index";
        }
    }

    @GetMapping(ROUTE_SHOW)
    public String show(@PathVariable Long id, Model model) {
        return kaeuferService.getKaeufer(id)
                .map(k -> {
                    model.addAttribute("kaeufer", k);
                    return "kaeufer/show";
                })
                .orElse("kaeufer/index");
    }

    @GetMapping(ROUTE_NEW)
    public String showCreateForm(Model model) {
        model.addAttribute("newKaeufer", new CreateKaeuferForm());
        return "kaeufer/create";
    }

    @PostMapping(ROUTE_CREATE)
    public String handleCreateForm(@Valid @ModelAttribute("newKaeufer") CreateKaeuferForm form,
                                   BindingResult result,
                                   Model model) {
        if (result.hasErrors()) {
            return "kaeufer/create";
        }

        KaeuferCreateCommand command = new KaeuferCreateCommand(
                form.getVorname(),
                form.getNachname(),
                form.getTelefonnummer(),
                form.getEmail(),
                new Adresse(form.getStrasse(), form.getHausnummer(), form.getPlz(), form.getOrt())
        );

        kaeuferService.createKaeufer(apiKey, command);

        return "redirect:" + BASE_URL;
    }

    @GetMapping(ROUTE_DELETE)
    public String deleteAuto(@PathVariable Long id) {
        kaeuferService.deleteKaeufer(apiKey, id);
        return "redirect:" + BASE_URL;
    }
}