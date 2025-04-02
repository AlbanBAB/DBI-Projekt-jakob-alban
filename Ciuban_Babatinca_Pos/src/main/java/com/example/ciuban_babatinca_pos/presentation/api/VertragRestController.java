package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragCreateCommand;
import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragUpdateAutoCommand;
import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragUpdateKaeuferCommand;
import com.example.ciuban_babatinca_pos.domain.Vertrag;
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

    @PostMapping
    public ResponseEntity<VertragDto> createVertrag(@RequestHeader("apiKey") String apiKey,@RequestBody VertragDto vertragDto) {
        Vertrag vertrag = vertragService.createVertrag(
                apiKey,
                new VertragCreateCommand(
                        vertragDto.auto().id(),
                vertragDto.kaeufer().id(),
                vertragDto.verkaeufer().id()
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(new VertragDto(vertrag));
    }

    @PutMapping("/{vertragId}/kaeufer")
    public ResponseEntity<VertragDto> updateVertragKaeufer(@PathVariable String apiKey,@RequestBody VertragUpdateKaeuferCommand command) {
        Vertrag vertrag = vertragService.updateVertragKaeufer(apiKey,command);
        return ResponseEntity.ok(new VertragDto(vertrag));
    }

    @PutMapping("/{vertragId}/auto")
    public ResponseEntity<VertragDto> updateVertragAuto(@RequestHeader("apiKey") String apiKey,@RequestBody VertragUpdateAutoCommand command) {
        Vertrag vertrag = vertragService.updateVertragAuto(apiKey,command);
        return ResponseEntity.ok(new VertragDto(vertrag));
    }

    @DeleteMapping("/{vertragId}")
    public ResponseEntity<Void> deleteVertrag(@PathVariable String apiKey,@PathVariable Long vertragId) {
        vertragService.deleteVertrag(apiKey,vertragId);
        return ResponseEntity.noContent().build();
    }

@ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(Throwable ex) {
        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,"Something went wrong");
        var errorResponse = ErrorResponse.builder(ex, problemDetail).build();
        return ResponseEntity.internalServerError().body(errorResponse);
    }
}
