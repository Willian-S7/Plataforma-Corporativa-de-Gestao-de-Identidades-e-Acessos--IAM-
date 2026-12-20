package com.wil.gestao_de_identidades_e_acessos.presentation.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AlterarSenhaInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AutenticarUsuarioInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RedefinirSenhaInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.AutenticarUsuarioOutput;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.AlterarSenhaUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.AutenticarUsuarioUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.RedefinirSenhaUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.RenovarTokensUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.RevogarSessaoAutenticacaoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.SolicitarRecuperacaoSenhaUseCase;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.AlterarSenhaRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.AutenticarUsuarioRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.RedefinirSenhaRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.RenovarTokensRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.SolicitarRecuperacaoSenhaRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.response.TokenResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class UsuarioAuthenticationController {

    private final AutenticarUsuarioUseCase autenticarUsuarioUseCase;
    private final RevogarSessaoAutenticacaoUseCase revogarSessaoAutenticacaoUseCase;
    private final RenovarTokensUseCase renovarTokensUseCase;
    private final AlterarSenhaUseCase alterarSenhaUseCase;
    private final SolicitarRecuperacaoSenhaUseCase solicitarRecuperacaoSenhaUseCase;
    private final RedefinirSenhaUseCase redefinirSenhaUseCase;

    public UsuarioAuthenticationController(AutenticarUsuarioUseCase autenticarUsuarioUseCase, RevogarSessaoAutenticacaoUseCase revogarSessaoAutenticacaoUseCase, RenovarTokensUseCase renovarTokensUsecase, AlterarSenhaUseCase alterarSenhaUseCase, SolicitarRecuperacaoSenhaUseCase solicitarRecuperacaoSenhaUseCase, RedefinirSenhaUseCase redefinirSenhaUseCase) {
        this.autenticarUsuarioUseCase = autenticarUsuarioUseCase;
        this.revogarSessaoAutenticacaoUseCase = revogarSessaoAutenticacaoUseCase;
        this.renovarTokensUseCase = renovarTokensUsecase;
        this.alterarSenhaUseCase = alterarSenhaUseCase;
        this.solicitarRecuperacaoSenhaUseCase = solicitarRecuperacaoSenhaUseCase;
        this.redefinirSenhaUseCase = redefinirSenhaUseCase;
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

    @PostMapping("/logout")
    public ResponseEntity<Void> revogar(@AuthenticationPrincipal Jwt jwt) {

        Long usuarioId = Long.parseLong(jwt.getSubject());
        UUID sessaoId = UUID.fromString(jwt.getClaimAsString("sid"));

        revogarSessaoAutenticacaoUseCase.revogarSessao(usuarioId, sessaoId);

        return ResponseEntity.noContent().build();    
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> atualizarToken(@RequestBody @Valid RenovarTokensRequest request) {

        AutenticarUsuarioOutput token = renovarTokensUseCase.renovar(request.refreshToken());

        return ResponseEntity.ok(toDTO(token));
    }

    @PatchMapping("/senha")
    public ResponseEntity<Void> alterarSenha(@AuthenticationPrincipal Jwt jwt, @RequestBody @Valid AlterarSenhaRequest request) {

        Long usuarioId = Long.parseLong(jwt.getSubject());

        AlterarSenhaInput input = new AlterarSenhaInput(usuarioId, request.senhaAtual(), request.novaSenha());

        alterarSenhaUseCase.alterarSenha(input);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/recuperacao-senha")
    public ResponseEntity<Void> recuperarSenha(@RequestBody @Valid SolicitarRecuperacaoSenhaRequest request){
        solicitarRecuperacaoSenhaUseCase.solicitarRecuperacao(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/redefinir-senha")
    public ResponseEntity<Void> redefinirSenha(@RequestBody @Valid RedefinirSenhaRequest request) {

        RedefinirSenhaInput input = new RedefinirSenhaInput(request.token(), request.novaSenha());

        redefinirSenhaUseCase.redefinirSenha(input);

        return ResponseEntity.noContent().build();
    }
}
