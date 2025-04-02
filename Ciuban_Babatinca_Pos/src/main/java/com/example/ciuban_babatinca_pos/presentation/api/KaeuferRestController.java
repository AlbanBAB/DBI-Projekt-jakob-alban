package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.domain.Adresse;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import com.example.ciuban_babatinca_pos.dtos.KaeuferDto;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/kaeufer")
public class KaeuferRestController {
    private final KaeuferService kaeuferService;

    @GetMapping
    public ResponseEntity<List<KaeuferDto>> getAllKaeufers() {
        return ResponseEntity.ok(kaeuferService.getAll()
                .stream()
                .map(KaeuferDto::new).toList());
    }

@GetMapping("/{kaeueferId}")
    public ResponseEntity<KaeuferDto> getKaeufer(@PathVariable Long kaeuferId) {
        return kaeuferService.getKaeufer(kaeuferId)
                .map(KaeuferDto::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

    }


    @PostMapping
    public ResponseEntity<KaeuferDto> createKaeufer(@RequestBody KaeuferDto kaeuferDto) {
        Kaeufer kaeufer = kaeuferService.createKaeufer(
                kaeuferDto.vorname(),
                kaeuferDto.nachname(),
                kaeuferDto.tel(),
                kaeuferDto.email(),
                kaeuferDto.adresse()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(new KaeuferDto(kaeufer));
    }


    @PutMapping("/{kaeuferId}/email")
    public ResponseEntity<KaeuferDto> updateKaeuferEmail(@PathVariable Long kaeuferId, @RequestBody Email neueEmail) {
        Kaeufer kaeufer = kaeuferService.updateKaeuferemail(kaeuferId, neueEmail);
        return ResponseEntity.ok(new KaeuferDto(kaeufer));
    }

    @PutMapping("/{kaeuferId}/telefonnummer")
    public ResponseEntity<KaeuferDto> updateKaeuferTelefonnummer(@PathVariable Long kaeuferId, @RequestBody Telefonnummer neueTelefonnummer) {
        Kaeufer kaeufer = kaeuferService.updateKaeuferTel(kaeuferId, neueTelefonnummer);
        return ResponseEntity.ok(new KaeuferDto(kaeufer));
    }

    @PutMapping("/{kaeuferId}/adresse")
    public ResponseEntity<KaeuferDto> updateKaeuferAdresse(@PathVariable Long kaeuferId, @RequestBody Adresse neueAdresse) {
        Kaeufer kaeufer = kaeuferService.updateKaeuferAdr(kaeuferId, neueAdresse);
        return ResponseEntity.ok(new KaeuferDto(kaeufer));
    }

    @DeleteMapping("/{kaeuferId}")
    public ResponseEntity<Void> deleteKaeufer(@PathVariable Long kaeuferId) {
        kaeuferService.deleteKaeufer(kaeuferId);
        return ResponseEntity.noContent().build();
    }


    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(Throwable ex) {
        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,"Something went wrong");
        var errorResponse = ErrorResponse.builder(ex, problemDetail).build();
        return ResponseEntity.internalServerError().body(errorResponse);
    }
}