package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.dtos.GarageDto;
import com.example.ciuban_babatinca_pos.dtos.PersonDto;
import com.example.ciuban_babatinca_pos.service.GarageService;
import com.example.ciuban_babatinca_pos.service.PersonService;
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
@RequestMapping("/persons")
public class PersonRestController {
    private final PersonService personService;

    @GetMapping
    public ResponseEntity<List<PersonDto>> getAllPersons() {
        return ResponseEntity.ok(personService.getAll()
                .stream()
                .map(PersonDto::new).toList());
    }


    public ResponseEntity<PersonDto> getPerson(@PathVariable Long personId) {
        return personService.getPerson(personId)
                .map(PersonDto::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

    }

    public ResponseEntity<ErrorResponse> handleAllExceptions(Throwable ex) {
        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,"Something went wrong");
        var errorResponse = ErrorResponse.builder(ex, problemDetail).build();
        return ResponseEntity.internalServerError().body(errorResponse);
    }
}