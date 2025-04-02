package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import com.example.ciuban_babatinca_pos.dtos.MitarbeiterDto;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mitarbeiters")
public class MitarbeiterRestController {
    private final MitarbeiterService mitarbeiterService;

    @GetMapping
    public ResponseEntity<List<MitarbeiterDto>> getAllMitarbeiters() {
        return ResponseEntity.ok(mitarbeiterService.getAll()
                .stream()
                .map(MitarbeiterDto::new).toList());
    }

@GetMapping("/{mitarbeiterId}")
    public ResponseEntity<MitarbeiterDto> getMitarbeiter(@PathVariable Long mitarbeiterId) {
        return mitarbeiterService.getMitarbeiter(mitarbeiterId)
                .map(MitarbeiterDto::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

    }

    @PostMapping
    public ResponseEntity<MitarbeiterDto> createMitarbeiter(@RequestBody MitarbeiterDto mitarbeiterDto) {
        Mitarbeiter mitarbeiter = mitarbeiterService.createMitarbeiter(
                mitarbeiterDto.vorname(),
                mitarbeiterDto.nachname(),
                mitarbeiterDto.tel(),
                mitarbeiterDto.email(),
                mitarbeiterDto.typ()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(new MitarbeiterDto(mitarbeiter));
    }

    @PutMapping("/{mitarbeiterId}/email")
    public ResponseEntity<MitarbeiterDto> updateMitarbeiterEmail(@PathVariable Long mitarbeiterId, @RequestBody Email neueEmail) {
        Mitarbeiter mitarbeiter = mitarbeiterService.updateMitarbeiteremail(mitarbeiterId, neueEmail);
        return ResponseEntity.ok(new MitarbeiterDto(mitarbeiter));
    }

    @PutMapping("/{mitarbeiterId}/telefonnummer")
    public ResponseEntity<MitarbeiterDto> updateMitarbeiterTelefonnummer(@PathVariable Long mitarbeiterId, @RequestBody Telefonnummer neueTelefonnummer) {
        Mitarbeiter mitarbeiter = mitarbeiterService.updateMitarbeitertel(mitarbeiterId, neueTelefonnummer);
        return ResponseEntity.ok(new MitarbeiterDto(mitarbeiter));
    }

    @DeleteMapping("/{mitarbeiterId}")
    public ResponseEntity<Void> deleteMitarbeiter(@PathVariable Long mitarbeiterId) {
        mitarbeiterService.deleteMitarbeiter(mitarbeiterId);
        return ResponseEntity.noContent().build();
    }


    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(Throwable ex) {
        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,"Something went wrong");
        var errorResponse = ErrorResponse.builder(ex, problemDetail).build();
        return ResponseEntity.internalServerError().body(errorResponse);
    }
}