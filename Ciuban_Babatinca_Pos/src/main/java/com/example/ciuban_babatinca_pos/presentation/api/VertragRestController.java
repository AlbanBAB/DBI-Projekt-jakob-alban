package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.dtos.VertragDto;
import com.example.ciuban_babatinca_pos.service.VertragService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/vertrags")
public class VertragRestController {
    private final VertragService vertragService;

    @GetMapping
    public ResponseEntity<List<VertragDto>> getAllVertrags() {
        return ResponseEntity.ok(vertragService.getAll()
                .stream()
                .map(VertragDto::new).toList());
    }

@GetMapping("/{vertragId}")
    public ResponseEntity<VertragDto> getVertrag(@PathVariable Long vertragId) {
        return vertragService.getVertrag(vertragId)
                .map(VertragDto::new)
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
