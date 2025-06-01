package com.example.ciuban_babatinca_pos.springsecurity;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/hello")
public class WebController {
    @GetMapping
    public String hello(){
        return "Hello";
    }


}
