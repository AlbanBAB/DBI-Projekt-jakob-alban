package com.example.ciuban_babatinca_pos.presentation.api.hateoas;

import com.example.ciuban_babatinca_pos.dtos.MitarbeiterDto;
import com.example.ciuban_babatinca_pos.service.MitarbeiterService;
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
@RequestMapping("/hateoas/mitarbeiter")
public class MitarbeiterHateoasRestController {

    private final MitarbeiterService mitarbeiterService;

    @GetMapping
    public ResponseEntity<List<EntityModel<MitarbeiterDto>>> getAllMitarbeiter() {
        List<EntityModel<MitarbeiterDto>> mitarbeiterDtos = mitarbeiterService.getAll()
                .stream()
                .map(mitarbeiter -> EntityModel.of(new MitarbeiterDto(mitarbeiter),
                        linkTo(MitarbeiterHateoasRestController.class).slash(mitarbeiter.getId()).withSelfRel(),
                        linkTo(MitarbeiterHateoasRestController.class).slash(mitarbeiter.getId()).slash("edit").withRel("edit")))
                .collect(Collectors.toList());

        return ResponseEntity.ok(mitarbeiterDtos);
    }

    @GetMapping("/{mitarbeiterId}")
    public ResponseEntity<EntityModel<MitarbeiterDto>> getMitarbeiter(@PathVariable Long mitarbeiterId) {
        return mitarbeiterService.getMitarbeiter(mitarbeiterId)
                .map(mitarbeiter -> {
                    MitarbeiterDto mitarbeiterDto = new MitarbeiterDto(mitarbeiter);
                    EntityModel<MitarbeiterDto> resource = EntityModel.of(mitarbeiterDto,
                            linkTo(MitarbeiterHateoasRestController.class).slash(mitarbeiterId).withSelfRel(),
                            linkTo(MitarbeiterHateoasRestController.class).slash("mitarbeiter").withRel("all"));
                    return ResponseEntity.ok(resource);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + ex.getMessage());
    }
}
