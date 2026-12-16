package com.wil.gestao_de_identidades_e_acessos.presentation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AutenticarUsuarioInput;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.AutenticarUsuarioUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.AutenticarUsuarioRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.response.UsuarioResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class UsuarioAuthenticationController {

    private final AutenticarUsuarioUseCase autenticarUsuarioUseCase;

    public UsuarioAuthenticationController(AutenticarUsuarioUseCase autenticarUsuarioUseCase) {
        this.autenticarUsuarioUseCase = autenticarUsuarioUseCase;
    }

    private UsuarioResponse toDTO(Usuario usuario) {
        return new UsuarioResponse(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getStatus(),
            usuario.getDataCriacao(),
            usuario.getDataAtualizacao(),
            usuario.getDepartamentoId()
        );
    }

    @PostMapping("/login")
    public ResponseEntity<Void> autenticar(@RequestBody @Valid AutenticarUsuarioRequest request) {

        AutenticarUsuarioInput input = new AutenticarUsuarioInput(
            request.email(),
            request.senha()
        );
        
        return ResponseEntity.noContent().build();
    }
}
