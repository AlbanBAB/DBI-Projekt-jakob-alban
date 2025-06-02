package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.commands.PersonCommands.PersonCreateCommand;
import com.example.ciuban_babatinca_pos.commands.PersonCommands.PersonUpdateEmailCommand;
import com.example.ciuban_babatinca_pos.commands.PersonCommands.PersonUpdateTelCommand;
import com.example.ciuban_babatinca_pos.domain.Email;
import com.example.ciuban_babatinca_pos.domain.Person;
import com.example.ciuban_babatinca_pos.domain.Telefonnummer;
import com.example.ciuban_babatinca_pos.dtos.GarageDto;
import com.example.ciuban_babatinca_pos.dtos.PersonDto;
import com.example.ciuban_babatinca_pos.dtos.VertragDto;
import com.example.ciuban_babatinca_pos.service.GarageService;
import com.example.ciuban_babatinca_pos.service.PersonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/persons")
public class PersonRestController {
    private final PersonService personService;

    @GetMapping
    public ResponseEntity<List<PersonDto>> getAllPersons() {
        List<PersonDto> personen= personService.getAll()
                .stream()
                .map(PersonDto::new)
                .collect(Collectors.toList());
        if (personen.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(personen);
    }

@GetMapping("/{personId}")
    public ResponseEntity<PersonDto> getPerson(@PathVariable Long personId) {
        return personService.getPerson(personId)
                .map(PersonDto::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

    }

    @PostMapping
    public ResponseEntity<PersonDto> createPerson(@RequestHeader("apiKey") String apiKey,@RequestBody PersonDto personDto) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate date = LocalDate.parse(personDto.geb(), formatter);
        Person person = personService.createPerson(
                apiKey,
                new PersonCreateCommand(
                        personDto.vorname(),
                        personDto.nachname(),
                        date,
                        personDto.tel(),
                        personDto.email()
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(new PersonDto(person));
    }

    @PutMapping("/{apiKey}/email")
    public ResponseEntity<PersonDto> updatePersonEmail(@PathVariable String apiKey,@RequestBody PersonUpdateEmailCommand command) {
        Person person = personService.updatePersonEmail(apiKey,command);
        return ResponseEntity.ok(new PersonDto(person));
    }

    @PutMapping("/{apiKey}/telefonnummer")
    public ResponseEntity<PersonDto> updatePersonTelefonnummer(@PathVariable String apiKey,@RequestBody PersonUpdateTelCommand command) {
        Person person = personService.updatePersonTel(apiKey,command);
        return ResponseEntity.ok(new PersonDto(person));
    }

    @DeleteMapping("/{apiKey}/{personId}")
    public ResponseEntity<Void> deletePerson(@PathVariable String apiKey,@PathVariable Long personId) {
        personService.deletePerson(apiKey,personId);
        return ResponseEntity.noContent().build();
    }



}