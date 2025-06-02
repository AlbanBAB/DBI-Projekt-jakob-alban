package com.example.ciuban_babatinca_pos.presentation.api.ApiKey;

import com.example.ciuban_babatinca_pos.service.ApiKey.ApiKeyService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api-keys")
public class ApiKeyController {

    private final ApiKeyService apiKeyService;
    @Value("${app.api-key}")
    private String globalApiKey;

    @PostMapping("/generate/{username}")
    public ResponseEntity<String> generateApiKey(@PathVariable String username) {
        String apiKey = String.valueOf(apiKeyService.validateApiKey(globalApiKey));
        return ResponseEntity.ok(apiKey);
    }


    @GetMapping("/validate/{apiKey}")
    public ResponseEntity<String> validateApiKey(@PathVariable String apiKey) {
        return apiKeyService.validateApiKey(apiKey)
                .map(username -> ResponseEntity.ok("Valid API Key for user: " + username))
                .orElse(ResponseEntity.status(401).body("Invalid API Key"));
    }
}