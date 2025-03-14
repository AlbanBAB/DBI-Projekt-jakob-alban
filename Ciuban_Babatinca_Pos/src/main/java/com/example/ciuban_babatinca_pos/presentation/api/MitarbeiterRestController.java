package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.dtos.MitarbeiterDto;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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


    public ResponseEntity<MitarbeiterDto> getMitarbeiter(@PathVariable Long mitarbeiterId) {
        return mitarbeiterService.getMitarbeiter(mitarbeiterId)
                .map(MitarbeiterDto::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

    }

    public ResponseEntity<ErrorResponse> handleAllExceptions(Throwable ex) {
        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,"Something went wrong");
        var errorResponse = ErrorResponse.builder(ex, problemDetail).build();
        return ResponseEntity.internalServerError().body(errorResponse);
    }
}