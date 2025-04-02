package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.AutoCommands.AutoUpdateFarbeCommand;
import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageCreateCommand;
import com.example.ciuban_babatinca_pos.commands.GarageCommands.GarageUpdateAufsichtCommand;
import com.example.ciuban_babatinca_pos.domain.Auto;
import com.example.ciuban_babatinca_pos.domain.Garage;
import com.example.ciuban_babatinca_pos.dtos.AutoDto;
import com.example.ciuban_babatinca_pos.service.GarageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;
import com.example.ciuban_babatinca_pos.dtos.GarageDto;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/garages")
public class GarageRestController {
    private final GarageService garageService;

    @GetMapping
    public ResponseEntity<List<GarageDto>> getAllGarages() {
        return ResponseEntity.ok(garageService.getAll()
                .stream()
                .map(GarageDto::new).toList());
    }

@GetMapping("/{garageId}")
    public ResponseEntity<GarageDto> getGarage(@PathVariable Long garageId) {
        return garageService.getGarage(garageId)
                .map(GarageDto::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

    }

    @PostMapping
    public ResponseEntity<GarageDto> createGarage(@RequestHeader("apiKey") String apiKey, @RequestBody GarageDto garageDto) {
        Garage garage = garageService.createGarage(
                apiKey,
                new GarageCreateCommand(
                garageDto.bezeichnung(),
                garageDto.plaetze(),
                garageDto.adresse(),
                garageDto.aufsicht().getId().id()
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(new GarageDto(garage));
    }

    @PutMapping("/{apiKey}/mitarbeiter")
    public ResponseEntity<GarageDto> updateGaragemitarbeiter(@PathVariable String apiKey,@RequestBody GarageUpdateAufsichtCommand command) {
        Garage garage = garageService.updateGaragemitarbeiter(apiKey,command);
        return ResponseEntity.ok(new GarageDto(garage));
    }



    @DeleteMapping("/{apiKey}")
    public ResponseEntity<Void> deleteGarage(@PathVariable String apiKey, @PathVariable Long garageId) {
        garageService.deleteGarage(apiKey,garageId);
        return ResponseEntity.noContent().build();
    }



    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(Throwable ex) {
        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,"Something went wrong");
        var errorResponse = ErrorResponse.builder(ex, problemDetail).build();
        return ResponseEntity.internalServerError().body(errorResponse);
    }
}
