package com.example.ciuban_babatinca_pos.springsecurity;

import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.proc.SecurityContext;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@RequiredArgsConstructor
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final RsaKeyProperties rsaKeys;


    @Bean
    public InMemoryUserDetailsManager userDetailsManager() {
        return new InMemoryUserDetailsManager(
                User.withUsername("albob")
                        .password("{noop}nooppassword")
                        .authorities("read")
                        .build()
        );
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher("/token", "/**")
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().authenticated()
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/autos/index", true)
                        .permitAll())

                .httpBasic(Customizer.withDefaults())
                .build();
    }


    //**

    @Bean
    @Order(2)
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                // 1) CSRF standardmäßig anlassen, weil Thymeleaf-Formulare es brauchen
                .csrf(csrf -> csrf.disable()) // oder: .csrf(csrf -> csrf.withDefaults())

                // 2) Hier erlauben wir Public Endpoints
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/error", "/logout/**").permitAll()
                        .anyRequest().authenticated()
                )

                // 3) Formular‐Login (Spring Boot stellt automatisch "/login" bereit, falls du keine eigene Seite hast)
                .formLogin(formLogin -> formLogin
                                // Nach Login immer auf "/persons" weiterleiten (kannst du anpassen)
                                .defaultSuccessUrl("/persons", true)
                        // Wenn du später ein eigenes Login-Template baust, setze hier: .loginPage("/login")
                )

                // 4) HTTP Basic ausschalten (weil wir per Formular einloggen)
                .httpBasic(basic -> basic.disable())

                .build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        // EXACTLY like in deinem Screenshot: mit rsaKeys.publicKey()
        return NimbusJwtDecoder.withPublicKey(rsaKeys.publicKey()).build();
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        // JWK bauen, genau wie auf dem Bild
        JWK jwk = new RSAKey.Builder(rsaKeys.publicKey())
                .privateKey(rsaKeys.privateKey())
                .build();
        // JWKSet und ImmutableJWKSet genauso wie im Screenshot
        ImmutableJWKSet<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(jwk));
        // NimbusJwtEncoder mit diesem jwkSource
        return new NimbusJwtEncoder(jwkSource);
    }
}

