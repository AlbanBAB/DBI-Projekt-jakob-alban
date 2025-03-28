package com.example.ciuban_babatinca_pos.presentation.api.hateoas;

import com.example.ciuban_babatinca_pos.dtos.AutoDto;
import com.example.ciuban_babatinca_pos.service.AutoService;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.stream.Collectors;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@RequiredArgsConstructor
@RestController
@RequestMapping("/hateoas/autos")
public class AutoHateoasRestController {

    private final AutoService autoService;

    @GetMapping
    public ResponseEntity<List<EntityModel<AutoDto>>> getAllAutos() {
        List<EntityModel<AutoDto>> autoDtos = autoService.getAll()
                .stream()
                .map(auto -> EntityModel.of(new AutoDto(auto),
                        linkTo(AutoHateoasRestController.class).slash(auto.getAutoId().id()).withSelfRel(),
                        linkTo(AutoHateoasRestController.class).slash(auto.getAutoId().id()).slash("edit").withRel("edit")))
                .collect(Collectors.toList());

        return ResponseEntity.ok(autoDtos);
    }

    @GetMapping("/{autoId}")
    public ResponseEntity<EntityModel<AutoDto>> getAuto(@PathVariable Long autoId) {
        return autoService.getAuto(autoId)
                .map(auto -> {
                    AutoDto autoDto = new AutoDto(auto);
                    EntityModel<AutoDto> resource = EntityModel.of(autoDto,
                            linkTo(AutoHateoasRestController.class).slash(autoId).withSelfRel(),
                            linkTo(AutoHateoasRestController.class).slash("autos").withRel("all"));
                    return ResponseEntity.ok(resource);
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + ex.getMessage());
    }
}
