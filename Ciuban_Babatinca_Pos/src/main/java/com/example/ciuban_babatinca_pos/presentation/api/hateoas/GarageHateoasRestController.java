package com.example.ciuban_babatinca_pos.presentation.api.hateoas;

import com.example.ciuban_babatinca_pos.dtos.GarageDto;
import com.example.ciuban_babatinca_pos.service.GarageService;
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
@RequestMapping("/hateoas/garages")
public class GarageHateoasRestController {

    private final GarageService garageService;

    @GetMapping
    public ResponseEntity<List<EntityModel<GarageDto>>> getAllGarages() {
        List<EntityModel<GarageDto>> garageDtos = garageService.getAll()
                .stream()
                .map(garage -> EntityModel.of(new GarageDto(garage),
                        linkTo(GarageHateoasRestController.class).slash(garage.getId().id()).withSelfRel(),
                        linkTo(GarageHateoasRestController.class).slash(garage.getId().id()).slash("edit").withRel("edit")))
                .collect(Collectors.toList());

        return ResponseEntity.ok(garageDtos);
    }

    @GetMapping("/{garageId}")
    public ResponseEntity<EntityModel<GarageDto>> getGarage(@PathVariable Long garageId) {
        return garageService.getGarage(garageId)
                .map(garage -> {
                    GarageDto garageDto = new GarageDto(garage);
                    EntityModel<GarageDto> resource = EntityModel.of(garageDto,
                            linkTo(GarageHateoasRestController.class).slash(garageId).withSelfRel(),
                            linkTo(GarageHateoasRestController.class).slash("garages").withRel("all"));
                    return ResponseEntity.ok(resource);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + ex.getMessage());
    }
}
