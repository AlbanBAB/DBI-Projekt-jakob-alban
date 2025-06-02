package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.domain.User;
import com.example.ciuban_babatinca_pos.domain.User.UserId;
import com.example.ciuban_babatinca_pos.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;

/**
 * REST‐Controller für User‐CRUD über JSON.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserRestController {

    private final UserService userService;

    /**
     * GET /api/users
     * Gibt alle Benutzer als JSON‐Array zurück.
     */
    @GetMapping
    public ResponseEntity<List<User>> getAll() {
        List<User> users = userService.findAll();
        return ResponseEntity.ok(users);
    }

    /**
     * GET /api/users/{id}
     * Gibt einen einzelnen Benutzer (falls vorhanden) oder 404 zurück.
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getById(@PathVariable("id") long rawId) {
        UserId id = new UserId(rawId);
        Optional<User> optional = userService.findById(id);
        return optional
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * POST /api/users
     * Fügt einen neuen Benutzer hinzu. Im RequestBody steht ein JSON‐Objekt ohne id.
     * Beispiel‐Payload:
     * {
     *   "username": "david",
     *   "password": "geheim"
     * }
     */
    @PostMapping
    public ResponseEntity<User> create(@RequestBody User user) {
        // ID‐Feld im eingehenden JSON wird ignoriert / überschrieben
        user.setId(new UserId(0));
        User saved = userService.create(user);
        return ResponseEntity
                .created(URI.create("/api/users/" + saved.getId().id()))
                .body(saved);
    }

    /**
     * PUT /api/users/{id}
     * Aktualisiert einen existierenden Benutzer.
     * Im RequestBody müssen username und password stehen (id wird aus Path übernommen).
     */
    @PutMapping("/{id}")
    public ResponseEntity<User> update(
            @PathVariable("id") long rawId,
            @RequestBody User userPayload
    ) {
        UserId id = new UserId(rawId);
        userPayload.setId(id);
        User updated = userService.update(id, userPayload);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/users/{id}
     * Entfernt den Benutzer mit der gegebenen ID (404, falls nicht vorhanden).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") long rawId) {
        UserId id = new UserId(rawId);
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
