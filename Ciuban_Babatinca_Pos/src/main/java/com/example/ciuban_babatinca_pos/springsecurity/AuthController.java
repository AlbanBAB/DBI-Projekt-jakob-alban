package com.example.ciuban_babatinca_pos.springsecurity;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@Log4j2
@RequiredArgsConstructor

@RestController
public class AuthController {

private final TokenService tokenService;


@PostMapping("/token")
    public String token(Authentication authentication) {
       log.debug("Token requested for user:'{}'", authentication.getName());
       String token = tokenService.generateToken(authentication);
         log.debug("Token generated: '{}'", token);
         return token;
    }
}
