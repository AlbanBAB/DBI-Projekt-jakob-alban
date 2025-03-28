package com.example.ciuban_babatinca_pos.service.ApiKey;

import com.example.ciuban_babatinca_pos.foundation.Base58;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@NoArgsConstructor
public class ApiKeyService {
    private final Map<String, String> apiKeys = new HashMap<>();

    public String generateApiKey(String username) {
        String apiKey = Base58.randomString(32);
        apiKeys.put(apiKey, username);
        return apiKey;
    }

    public Optional<String> validateApiKey(String apiKey) {
        return Optional.ofNullable(apiKeys.get(apiKey));
    }
}
