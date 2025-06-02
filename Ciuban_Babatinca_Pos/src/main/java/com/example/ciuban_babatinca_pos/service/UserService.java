package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.User;
import com.example.ciuban_babatinca_pos.domain.User.UserId;
import com.example.ciuban_babatinca_pos.persistence.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;

    /**
     * Liefert alle Benutzer aus der Datenbank.
     */
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /**
     * Sucht einen Benutzer nach seiner UserId.
     */
    public Optional<User> findById(UserId id) {
        return userRepository.findById(id);
    }

    /**
     * Legt einen neuen User an.
     * Für eine neue Entität darf die id null oder (0) sein; JPA generiert den Wert.
     */
    public User create(User user) {
        // Benutzername muss eindeutig sein
        userRepository.findByUsername(user.getUsername())
                .ifPresent(u -> { throw new IllegalArgumentException("Username bereits vergeben"); });
        return userRepository.save(user);
    }

    /**
     * Aktualisiert einen existierenden User. Erst sucht man nach dem Record,
     * dann werden die Felder (außer der id) überschrieben und gespeichert.
     */
    public User update(UserId id, User updatedUser) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User mit ID " + id.id() + " nicht gefunden"));
        existing.setUsername(updatedUser.getUsername());
        existing.setPassword(updatedUser.getPassword());
        return userRepository.save(existing);
    }

    /**
     * Löscht den User mit der gegebenen ID.
     */
    public void delete(UserId id) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User mit ID " + id.id() + " nicht gefunden"));
        userRepository.delete(existing);
    }
}
