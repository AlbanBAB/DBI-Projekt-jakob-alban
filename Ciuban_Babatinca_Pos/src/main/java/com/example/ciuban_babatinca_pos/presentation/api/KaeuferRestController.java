package com.example.ciuban_babatinca_pos.presentation.api;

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

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(Throwable ex) {
        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,"Something went wrong");
        var errorResponse = ErrorResponse.builder(ex, problemDetail).build();
        return ResponseEntity.internalServerError().body(errorResponse);
    }
}