package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoCreateCommand;
import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferCreateCommand;
import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferUpdateAdresseCommand;
import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.KaeuferCommands.KaeuferUpdateTelCommand;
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
    public ResponseEntity<KaeuferDto> createKaeufer(@RequestHeader("apiKey") String apiKey,@RequestBody KaeuferDto kaeuferDto) {
        Kaeufer kaeufer = kaeuferService.createKaeufer(
                apiKey,
                new KaeuferCreateCommand(
                        kaeuferDto.vorname(),
                        kaeuferDto.nachname(),
                        kaeuferDto.tel(),
                        kaeuferDto.email(),
                        kaeuferDto.adresse()
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(new KaeuferDto(kaeufer));
    }

    @PutMapping("/{kaeuferId}/email")
    public ResponseEntity<KaeuferDto> updateKaeuferEmail(@PathVariable String apiKey, @RequestBody KaeuferUpdateEmailCommand command) {
        Kaeufer kaeufer = kaeuferService.updateKaeuferEmail(apiKey,command);
        return ResponseEntity.ok(new KaeuferDto(kaeufer));
    }

    @PutMapping("/{kaeuferId}/telefonnummer")
    public ResponseEntity<KaeuferDto> updateKaeuferTelefonnummer(@PathVariable String apiKey,@RequestBody KaeuferUpdateTelCommand command) {
        Kaeufer kaeufer = kaeuferService.updateKaeuferTel(apiKey,command);
        return ResponseEntity.ok(new KaeuferDto(kaeufer));
    }

    @PutMapping("/{kaeuferId}/adresse")
    public ResponseEntity<KaeuferDto> updateKaeuferAdresse(@PathVariable String apiKey,@RequestBody KaeuferUpdateAdresseCommand command) {
        Kaeufer kaeufer = kaeuferService.updateKaeuferAdresse(apiKey,command);
        return ResponseEntity.ok(new KaeuferDto(kaeufer));
    }

    @DeleteMapping("/{kaeuferId}")
    public ResponseEntity<Void> deleteKaeufer(@PathVariable String apiKey,@PathVariable Long kaeuferId) {
        kaeuferService.deleteKaeufer(apiKey,kaeuferId);
        return ResponseEntity.noContent().build();
    }


    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(Throwable ex) {
        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,"Something went wrong");
        var errorResponse = ErrorResponse.builder(ex, problemDetail).build();
        return ResponseEntity.internalServerError().body(errorResponse);
    }
}