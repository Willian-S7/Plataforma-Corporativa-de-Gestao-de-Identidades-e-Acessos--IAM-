package com.wil.gestao_de_identidades_e_acessos.presentation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AutenticarUsuarioInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.AutenticarUsuarioOutput;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.AutenticarUsuarioUseCase;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.AutenticarUsuarioRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.response.TokenResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class UsuarioAuthenticationController {

    private final AutenticarUsuarioUseCase autenticarUsuarioUseCase;

    public UsuarioAuthenticationController(AutenticarUsuarioUseCase autenticarUsuarioUseCase) {
        this.autenticarUsuarioUseCase = autenticarUsuarioUseCase;
    }

    private TokenResponse toDTO(AutenticarUsuarioOutput output) {
        TokenResponse response = new TokenResponse(
            output.accessToken(),
            output.refreshToken(),
            output.expiresAt()
        );
        return response;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> autenticar(@RequestBody @Valid AutenticarUsuarioRequest request) {

        AutenticarUsuarioInput input = new AutenticarUsuarioInput(
            request.email(),
            request.senha()
        );

        AutenticarUsuarioOutput output = autenticarUsuarioUseCase.autenticarUsuario(input);

        return ResponseEntity.ok(toDTO(output));
    }
}
