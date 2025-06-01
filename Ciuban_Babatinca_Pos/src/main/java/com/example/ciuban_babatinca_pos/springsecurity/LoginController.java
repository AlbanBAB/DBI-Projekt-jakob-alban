// Datei: src/main/java/com/example/ciuban_babatinca_pos/presentation/www/LoginController.java
package com.example.ciuban_babatinca_pos.springsecurity;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String showLoginForm() {
        return "login/login";
    }
}
