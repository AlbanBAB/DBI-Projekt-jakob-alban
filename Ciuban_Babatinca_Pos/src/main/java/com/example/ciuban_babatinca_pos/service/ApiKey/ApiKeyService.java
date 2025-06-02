package com.example.ciuban_babatinca_pos.service.ApiKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ApiKeyService {

    @Value("${app.api-key}")
    private String globalApiKey;

    public Optional<String> validateApiKey(String apiKey) {
        if (globalApiKey.equals(apiKey)) {
            return Optional.of("GLOBAL_USER");
        }
        return Optional.empty();
    }
}
