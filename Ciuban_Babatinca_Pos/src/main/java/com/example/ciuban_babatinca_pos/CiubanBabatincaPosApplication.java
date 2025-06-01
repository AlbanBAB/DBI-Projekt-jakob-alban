package com.example.ciuban_babatinca_pos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@ConfigurationPropertiesScan("com.example.ciuban_babatinca_pos.springsecurity")

public class CiubanBabatincaPosApplication {

	public static void main(String[] args) {
		SpringApplication.run(CiubanBabatincaPosApplication.class, args);
	}

}
