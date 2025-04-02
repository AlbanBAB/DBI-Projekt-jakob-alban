package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import com.example.ciuban_babatinca_pos.dtos.GarageDto;
import com.example.ciuban_babatinca_pos.dtos.PersonDto;
import com.example.ciuban_babatinca_pos.service.GarageService;
import com.example.ciuban_babatinca_pos.service.PersonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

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

@GetMapping("/{personId}")
    public ResponseEntity<PersonDto> getPerson(@PathVariable Long personId) {
        return personService.getPerson(personId)
                .map(PersonDto::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

    }

    @PostMapping
    public ResponseEntity<PersonDto> createPerson(@RequestBody PersonDto personDto) {
        Person person = personService.createPerson(
                personDto.vorname(),
                personDto.nachname(),
                personDto.geb(),
                personDto.tel(),
                personDto.email()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(new PersonDto(person));
    }

    @PutMapping("/{personId}/email")
    public ResponseEntity<PersonDto> updatePersonEmail(@PathVariable Long personId, @RequestBody Email neueEmail) {
        Person person = personService.updatePersonemail(personId, neueEmail);
        return ResponseEntity.ok(new PersonDto(person));
    }

    @PutMapping("/{personId}/telefonnummer")
    public ResponseEntity<PersonDto> updatePersonTelefonnummer(@PathVariable Long personId, @RequestBody Telefonnummer neueTelefonnummer) {
        Person person = personService.updatePersonTel(personId, neueTelefonnummer);
        return ResponseEntity.ok(new PersonDto(person));
    }

    @DeleteMapping("/{personId}")
    public ResponseEntity<Void> deletePerson(@PathVariable Long personId) {
        personService.deletePerson(personId);
        return ResponseEntity.noContent().build();
    }

@ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(Throwable ex) {
        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,"Something went wrong");
        var errorResponse = ErrorResponse.builder(ex, problemDetail).build();
        return ResponseEntity.internalServerError().body(errorResponse);
    }
}