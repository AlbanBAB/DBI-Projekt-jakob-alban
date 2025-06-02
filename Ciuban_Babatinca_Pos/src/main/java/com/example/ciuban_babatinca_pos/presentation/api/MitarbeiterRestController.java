package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterCreateCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.MitarbeiterCommands.MitarbeiterUpdateTelCommand;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import com.example.ciuban_babatinca_pos.dtos.MitarbeiterDto;
import com.example.ciuban_babatinca_pos.dtos.PersonDto;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mitarbeiters")
public class MitarbeiterRestController {
    private final MitarbeiterService mitarbeiterService;

    @GetMapping
    public ResponseEntity<List<MitarbeiterDto>> getAllMitarbeiters() {
        List<MitarbeiterDto> mitarbeiter= mitarbeiterService.getAll()
                .stream()
                .map(MitarbeiterDto::new)
                .collect(Collectors.toList());
        if (mitarbeiter.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(mitarbeiter);
    }

@GetMapping("/{mitarbeiterId}")
    public ResponseEntity<MitarbeiterDto> getMitarbeiter(@PathVariable Long mitarbeiterId) {
        return mitarbeiterService.getMitarbeiter(mitarbeiterId)
                .map(MitarbeiterDto::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

    }

    @PostMapping
    public ResponseEntity<MitarbeiterDto> createMitarbeiter(@RequestHeader("ApiKey") String apiKey,@RequestBody MitarbeiterDto mitarbeiterDto) {
        Mitarbeiter mitarbeiter = mitarbeiterService.createMitarbeiter(
                apiKey,
                new MitarbeiterCreateCommand(
                mitarbeiterDto.vorname(),
                mitarbeiterDto.nachname(),
                mitarbeiterDto.tel(),
                mitarbeiterDto.email(),
                mitarbeiterDto.typ()
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(new MitarbeiterDto(mitarbeiter));
    }

    @PutMapping("/{apiKey}/email")
    public ResponseEntity<MitarbeiterDto> updateMitarbeiterEmail(@PathVariable String apiKey,@RequestBody MitarbeiterUpdateEmailCommand command) {
        Mitarbeiter mitarbeiter = mitarbeiterService.updateMitarbeiterEmail(apiKey,command);
        return ResponseEntity.ok(new MitarbeiterDto(mitarbeiter));
    }

    @PutMapping("/{apiKey}/telefonnummer")
    public ResponseEntity<MitarbeiterDto> updateMitarbeiterTelefonnummer(@PathVariable String apiKey,@RequestBody MitarbeiterUpdateTelCommand command) {
        Mitarbeiter mitarbeiter = mitarbeiterService.updateMitarbeiterTel(apiKey, command);
        return ResponseEntity.ok(new MitarbeiterDto(mitarbeiter));
    }

    @DeleteMapping("/{apiKey}/{mitarbeiterId}")
    public ResponseEntity<Void> deleteMitarbeiter(@PathVariable String apiKey, @PathVariable Long mitarbeiterId) {
        mitarbeiterService.deleteMitarbeiter(apiKey,mitarbeiterId);
        return ResponseEntity.noContent().build();
    }



}