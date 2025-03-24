package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.dtos.AutoDto;
import com.example.ciuban_babatinca_pos.service.AutoService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor

@RestController
@RequestMapping("/autos")
public class AutoRestController {

    private final AutoService autoservice;

    @GetMapping
   public ResponseEntity<List<AutoDto>> getAllAutos() {
       return ResponseEntity.ok(autoservice.getAll()
               .stream()
               .map(AutoDto::new).toList());
   }

@GetMapping("/{autoId}")
   public ResponseEntity<AutoDto> getAuto(@PathVariable Long autoId) {
        return autoservice.getAuto(autoId)
                .map(AutoDto::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

   }
@ExceptionHandler(Throwable.class)
   public ResponseEntity<ErrorResponse> handleAllExceptions(Throwable ex) {
       var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,"Something went wrong");
       var errorResponse = ErrorResponse.builder(ex, problemDetail).build();
       return ResponseEntity.internalServerError().body(errorResponse);
   }

}
