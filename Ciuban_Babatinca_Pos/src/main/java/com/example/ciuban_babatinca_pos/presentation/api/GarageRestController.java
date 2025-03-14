package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.service.GarageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/garages")
public class GarageRestController {
    private final GarageService garageService;


}
