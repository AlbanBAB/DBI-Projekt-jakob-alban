package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragCreateCommand;
import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragUpdateAutoCommand;
import com.example.ciuban_babatinca_pos.commands.VertragCommands.VertragUpdateKaeuferCommand;
import com.example.ciuban_babatinca_pos.domain.Vertrag;
import com.example.ciuban_babatinca_pos.dtos.AutoDto;
import com.example.ciuban_babatinca_pos.dtos.VertragDto;
import com.example.ciuban_babatinca_pos.service.VertragService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/vertrags")
public class VertragRestController {
    private final VertragService vertragService;

    @GetMapping
    public ResponseEntity<List<VertragDto>> getAllVertrags() {
        List<VertragDto> vertraege= vertragService.getAll()
                .stream()
                .map(VertragDto::new)
                .collect(Collectors.toList());
        if (vertraege.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(vertraege);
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

    @PutMapping("/{apiKey}/kaeufer")
    public ResponseEntity<VertragDto> updateVertragKaeufer(@PathVariable String apiKey,@RequestBody VertragUpdateKaeuferCommand command) {
        Vertrag vertrag = vertragService.updateVertragKaeufer(apiKey,command);
        return ResponseEntity.ok(new VertragDto(vertrag));
    }

    @PutMapping("/{apiKey}/auto")
    public ResponseEntity<VertragDto> updateVertragAuto(@RequestHeader("apiKey") String apiKey,@RequestBody VertragUpdateAutoCommand command) {
        Vertrag vertrag = vertragService.updateVertragAuto(apiKey,command);
        return ResponseEntity.ok(new VertragDto(vertrag));
    }

    @DeleteMapping("/{apiKey}/{vertragId}")
    public ResponseEntity<Void> deleteVertrag(@PathVariable String apiKey,@PathVariable Long vertragId) {
        vertragService.deleteVertrag(apiKey,vertragId);
        return ResponseEntity.noContent().build();
    }


}
