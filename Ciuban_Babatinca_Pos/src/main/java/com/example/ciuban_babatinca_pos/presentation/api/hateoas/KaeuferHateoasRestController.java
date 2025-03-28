package com.example.ciuban_babatinca_pos.presentation.api.hateoas;

import com.example.ciuban_babatinca_pos.dtos.KaeuferDto;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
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
@RequestMapping("/hateoas/kaeufer")
public class KaeuferHateoasRestController {

    private final KaeuferService kaeuferService;

    @GetMapping
    public ResponseEntity<List<EntityModel<KaeuferDto>>> getAllKaeufer() {
        List<EntityModel<KaeuferDto>> kaeuferDtos = kaeuferService.getAll()
                .stream()
                .map(kaeufer -> EntityModel.of(new KaeuferDto(kaeufer),
                        linkTo(KaeuferHateoasRestController.class).slash(kaeufer.getId()).withSelfRel(),
                        linkTo(KaeuferHateoasRestController.class).slash(kaeufer.getId()).slash("edit").withRel("edit")))
                .collect(Collectors.toList());

        return ResponseEntity.ok(kaeuferDtos);
    }

    @GetMapping("/{kaeuferId}")
    public ResponseEntity<EntityModel<KaeuferDto>> getKaeufer(@PathVariable Long kaeuferId) {
        return kaeuferService.getKaeufer(kaeuferId)
                .map(kaeufer -> {
                    KaeuferDto kaeuferDto = new KaeuferDto(kaeufer);
                    EntityModel<KaeuferDto> resource = EntityModel.of(kaeuferDto,
                            linkTo(KaeuferHateoasRestController.class).slash(kaeuferId).withSelfRel(),
                            linkTo(KaeuferHateoasRestController.class).slash("kaeufer").withRel("all"));
                    return ResponseEntity.ok(resource);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + ex.getMessage());
    }
}
