package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.dtos.AutoDto;
import com.example.ciuban_babatinca_pos.service.GarageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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


    public ResponseEntity<GarageDto> getGarage(@PathVariable Long garageId) {
        return garageService.getGarage(garageId)
                .map(GarageDto::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

    }

    public ResponseEntity<ErrorResponse> handleAllExceptions(Throwable ex) {
        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,"Something went wrong");
        var errorResponse = ErrorResponse.builder(ex, problemDetail).build();
        return ResponseEntity.internalServerError().body(errorResponse);
    }
}
