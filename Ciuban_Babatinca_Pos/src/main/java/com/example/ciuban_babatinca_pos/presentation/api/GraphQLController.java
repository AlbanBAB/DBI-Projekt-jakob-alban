package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.dtos.AutoDto;
import com.example.ciuban_babatinca_pos.service.AutoService;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.QueryMapping;

import java.util.List;

@RequiredArgsConstructor

public class GraphQLController {
    private final AutoService autoService;

    @QueryMapping
    public List<AutoDto> autos(){
        return autoService.getAll()
                .stream()
                .map(AutoDto::new)
                .toList();
    }


}
