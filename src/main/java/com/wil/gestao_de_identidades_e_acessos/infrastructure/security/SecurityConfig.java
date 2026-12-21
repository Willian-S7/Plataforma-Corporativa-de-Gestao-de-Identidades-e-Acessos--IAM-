package com.wil.gestao_de_identidades_e_acessos.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception{
        
         http.csrf(csrf -> csrf.ignoringRequestMatchers("/auth/login", "/auth/refresh", "/auth/recuperacao-senha", "/auth/redefinir-senha"))
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/usuarios", "/usuarios/**").authenticated()
            .requestMatchers("/departamentos", "/departamentos/**").authenticated()
            .requestMatchers("/roles", "/roles/**").authenticated()
            .requestMatchers(HttpMethod.POST, "/auth/logout").authenticated()
            .requestMatchers(HttpMethod.PATCH, "/auth/senha").authenticated()
            .requestMatchers("/grupos", "/grupos/**").authenticated()
            .requestMatchers(HttpMethod.GET, "/auth/sessoes").authenticated()
            .requestMatchers(HttpMethod.DELETE, "/auth/sessoes/{sessaoId}").authenticated()
            .requestMatchers(HttpMethod.DELETE, "/auth/sessoes").authenticated()
            .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/refresh", "/auth/recuperacao-senha", "/auth/redefinir-senha").permitAll()
            .requestMatchers(HttpMethod.GET, "/eventos-autenticacao").authenticated()
            .anyRequest().denyAll())
        .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)));

        return http.build();
    }
}
