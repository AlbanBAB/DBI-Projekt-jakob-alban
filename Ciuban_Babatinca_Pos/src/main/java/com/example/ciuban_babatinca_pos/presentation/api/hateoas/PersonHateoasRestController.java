package com.example.ciuban_babatinca_pos.presentation.api.hateoas;

import com.example.ciuban_babatinca_pos.dtos.PersonDto;
import com.example.ciuban_babatinca_pos.service.PersonService;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@RequiredArgsConstructor
@RestController
@RequestMapping("/hateoas/personen")
public class PersonHateoasRestController {

    private final PersonService personService;

    @GetMapping
    public ResponseEntity<List<EntityModel<PersonDto>>> getAllPersonen() {
        List<EntityModel<PersonDto>> personDtos = personService.getAll()
                .stream()
                .map(person -> EntityModel.of(new PersonDto(person),
                        linkTo(PersonHateoasRestController.class).slash(person.getId().id()).withSelfRel(),
                        linkTo(PersonHateoasRestController.class).slash(person.getId().id()).slash("edit").withRel("edit")))
                .collect(Collectors.toList());

        return ResponseEntity.ok(personDtos);
    }

    @GetMapping("/{personId}")
    public ResponseEntity<EntityModel<PersonDto>> getPerson(@PathVariable Long personId) {
        return personService.getPerson(personId)
                .map(person -> {
                    PersonDto personDto = new PersonDto(person);
                    EntityModel<PersonDto> resource = EntityModel.of(personDto,
                            linkTo(PersonHateoasRestController.class).slash(personId).withSelfRel(),
                            linkTo(PersonHateoasRestController.class).slash("personen").withRel("all"));
                    return ResponseEntity.ok(resource);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + ex.getMessage());
    }
}
