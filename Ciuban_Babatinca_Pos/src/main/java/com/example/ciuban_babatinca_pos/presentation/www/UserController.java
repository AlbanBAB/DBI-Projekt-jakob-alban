package com.example.ciuban_babatinca_pos.presentation.www;


import com.example.ciuban_babatinca_pos.domain.User;
import com.example.ciuban_babatinca_pos.domain.User.UserId;
import com.example.ciuban_babatinca_pos.presentation.www.forms.UserForm;
import com.example.ciuban_babatinca_pos.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * Spring MVC‐Controller, der Thymeleaf‐Templates bedient.
 */
@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    public static final String BASE_URL     = "/users";
    public static final String VIEW_INDEX   = "users/index";
    public static final String VIEW_SHOW    = "users/show";
    public static final String VIEW_CREATE  = "users/create";
    public static final String VIEW_EDIT    = "users/edit";

    // ──────────────────────────────────────────────────────────────────────────────
    // 1) Liste aller Benutzer anzeigen
    // GET /users
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping
    public String index(Model model) {
        model.addAttribute("users", userService.findAll());
        return VIEW_INDEX;
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // 2) Einzelnen Benutzer anzeigen
    // GET /users/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping("/{id}")
    public String show(@PathVariable("id") long rawId, Model model) {
        UserId id = new UserId(rawId);
        return userService.findById(id)
                .map(user -> {
                    model.addAttribute("user", user);
                    return VIEW_SHOW;
                })
                .orElse("redirect:" + BASE_URL);
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // 3) Formular zum Erstellen eines neuen Benutzers anzeigen
    // GET /users/new
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("userForm", new UserForm());
        return VIEW_CREATE;
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // 4) Neues Benutzer‐Formular verarbeiten
    // POST /users
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping
    public String handleCreateForm(
            @Valid @ModelAttribute("userForm") UserForm form,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            return VIEW_CREATE;
        }

        User user = User.builder()
                .id(new UserId(0)) // 0 → JPA generiert automatisch
                .username(form.getUsername())
                .password(form.getPassword())
                .build();

        userService.create(user);
        return "redirect:" + BASE_URL;
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // 5) Formular zum Bearbeiten eines existierenden Benutzers anzeigen
    // GET /users/{id}/edit
    // ──────────────────────────────────────────────────────────────────────────────
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") long rawId, Model model) {
        UserId id = new UserId(rawId);
        return userService.findById(id)
                .map(user -> {
                    UserForm form = new UserForm();
                    form.setUsername(user.getUsername());
                    form.setPassword(user.getPassword());
                    model.addAttribute("userForm", form);
                    model.addAttribute("userId", rawId);
                    return VIEW_EDIT;
                })
                .orElse("redirect:" + BASE_URL);
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // 6) Bearbeitungs‐Formular verarbeiten
    // POST /users/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping("/{id}")
    public String handleEditForm(
            @PathVariable("id") long rawId,
            @Valid @ModelAttribute("userForm") UserForm form,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("userId", rawId);
            return VIEW_EDIT;
        }

        UserId id = new UserId(rawId);
        User updated = User.builder()
                .id(id)
                .username(form.getUsername())
                .password(form.getPassword())
                .build();

        userService.update(id, updated);
        return "redirect:" + BASE_URL + "/" + rawId;
    }

    // ──────────────────────────────────────────────────────────────────────────────
    // 7) Benutzer löschen
    // DELETE /users/{id} oder alternativ GET /users/delete/{id}
    // ──────────────────────────────────────────────────────────────────────────────
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") long rawId) {
        UserId id = new UserId(rawId);
        userService.delete(id);
        return "redirect:" + BASE_URL;
    }
}
