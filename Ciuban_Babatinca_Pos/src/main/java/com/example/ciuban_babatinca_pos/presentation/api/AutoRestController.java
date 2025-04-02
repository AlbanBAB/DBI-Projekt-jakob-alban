package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoCreateCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateFarbeCommand;
import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateVorbesitzerCommand;
import com.example.ciuban_babatinca_pos.domain.Auto;
import com.example.ciuban_babatinca_pos.dtos.AutoDto;
import com.example.ciuban_babatinca_pos.service.AutoService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/autos")
public class AutoRestController {

    private final AutoService autoservice;

    @GetMapping
    public ResponseEntity<List<AutoDto>> getAllAutos() {
        return ResponseEntity.ok(autoservice.getAll()
                .stream()
                .map(AutoDto::new).toList());
    }

    @GetMapping("/{autoId}")
    public ResponseEntity<AutoDto> getAuto(@PathVariable Long autoId) {
        return autoservice.getAuto(autoId)
                .map(AutoDto::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

    }

    @PostMapping
    public ResponseEntity<AutoDto> createAuto(@RequestHeader("apiKey") String apiKey,@RequestBody AutoDto autoDto) {
        Auto auto = autoservice.createAuto(
             apiKey,
                new AutoCreateCommand(
                        autoDto.kennzeichen().toString(), // TODO: Wenn im Command der Kennzeichen geändert wird dann hier auch
                        autoDto.farbe(),
                        autoDto.vorbesitzer(),
                        autoDto.modell(),
                        autoDto.besitzer().id()
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(new AutoDto(auto));
    }


    @PutMapping("/{apiKey}/farbe")
    public ResponseEntity<AutoDto> updateAutoFarbe(@PathVariable String apiKey,  @RequestBody AutoUpdateFarbeCommand command) {
        Auto auto = autoservice.updateAutoFarbe(apiKey,command);
        return ResponseEntity.ok(new AutoDto(auto));
    }

    @PutMapping("/{apiKey}/vorbesitzer")
    public ResponseEntity<AutoDto> updateAutoVorbesitzer(@PathVariable String apiKey, @RequestBody AutoUpdateVorbesitzerCommand command) {
        Auto auto = autoservice.updateAutoVorbesitzer(apiKey, command);
        return ResponseEntity.ok(new AutoDto(auto));
    }


    @DeleteMapping("/{apiKey}")
    public ResponseEntity<Void> deleteAuto(@PathVariable String apiKey,@PathVariable Long autoId) {
        autoservice.deleteAuto(apiKey,autoId);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(Throwable ex) {
        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong");
        var errorResponse = ErrorResponse.builder(ex, problemDetail).build();
        return ResponseEntity.internalServerError().body(errorResponse);
    }

}
