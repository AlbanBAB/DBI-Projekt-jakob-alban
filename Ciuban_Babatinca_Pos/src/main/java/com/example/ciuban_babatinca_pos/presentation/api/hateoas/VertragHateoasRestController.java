package com.example.ciuban_babatinca_pos.presentation.api.hateoas;

import com.example.ciuban_babatinca_pos.dtos.VertragDto;
import com.example.ciuban_babatinca_pos.service.VertragService;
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
@RequestMapping("/hateoas/vertraege")
public class VertragHateoasRestController {

    private final VertragService vertragService;

    @GetMapping
    public ResponseEntity<List<EntityModel<VertragDto>>> getAllVertraege() {
        List<EntityModel<VertragDto>> vertragDtos = vertragService.getAll()
                .stream()
                .map(vertrag -> EntityModel.of(new VertragDto(vertrag),
                        linkTo(VertragHateoasRestController.class).slash(vertrag.getId().id()).withSelfRel(),
                        linkTo(VertragHateoasRestController.class).slash(vertrag.getId().id()).slash("edit").withRel("edit"),
                        linkTo(VertragHateoasRestController.class).slash(vertrag.getId().id()).slash("auto").withRel("auto"),
                        linkTo(VertragHateoasRestController.class).slash(vertrag.getId().id()).slash("kaeufer").withRel("kaeufer"),
                        linkTo(VertragHateoasRestController.class).slash(vertrag.getId().id()).slash("verkaeufer").withRel("verkaeufer")))
                .collect(Collectors.toList());

        return ResponseEntity.ok(vertragDtos);
    }

    @GetMapping("/{vertragId}")
    public ResponseEntity<EntityModel<VertragDto>> getVertrag(@PathVariable Long vertragId) {
        return vertragService.getVertrag(vertragId)
                .map(vertrag -> {
                    VertragDto vertragDto = new VertragDto(vertrag);
                    EntityModel<VertragDto> resource = EntityModel.of(vertragDto,
                            linkTo(VertragHateoasRestController.class).slash(vertragId).withSelfRel(),
                            linkTo(VertragHateoasRestController.class).slash("vertraege").withRel("all"),
                            linkTo(VertragHateoasRestController.class).slash(vertragId).slash("auto").withRel("auto"),
                            linkTo(VertragHateoasRestController.class).slash(vertragId).slash("kaeufer").withRel("kaeufer"),
                            linkTo(VertragHateoasRestController.class).slash(vertragId).slash("verkaeufer").withRel("verkaeufer"));
                    return ResponseEntity.ok(resource);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + ex.getMessage());
    }
}
