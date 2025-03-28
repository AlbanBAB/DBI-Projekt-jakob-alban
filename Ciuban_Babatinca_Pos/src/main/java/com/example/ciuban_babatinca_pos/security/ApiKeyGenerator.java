package com.example.ciuban_babatinca_pos.security;

import java.security.SecureRandom;
import com.example.ciuban_babatinca_pos.foundation.Base58;
public class ApiKeyGenerator {
    public static String generateApiKey() {

        byte[] randomBytes = new byte[32];
        new SecureRandom().nextBytes(randomBytes);

        return Base58.encode(randomBytes);
    }

    public static void main(String[] args) {
        System.out.println("Neuer API-Key: " + generateApiKey());
    }
}
