package com.wil.gestao_de_identidades_e_acessos.presentation.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AlterarSenhaInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AutenticarUsuarioInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RedefinirSenhaInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RevogarSessaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.AutenticarUsuarioOutput;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.AlterarSenhaUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.AutenticarUsuarioUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.BuscarSessoesAtivasUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.RedefinirSenhaUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.RenovarTokensUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.RevogarSessaoAutenticacaoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.RevogarTodasSessoesUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.SolicitarRecuperacaoSenhaUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.AlterarSenhaRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.AutenticarUsuarioRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.RedefinirSenhaRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.RenovarTokensRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.SolicitarRecuperacaoSenhaRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.response.SessaoAutenticacaoResponse;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.response.TokenResponse;

import jakarta.servlet.http.HttpServletRequest;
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
    private final BuscarSessoesAtivasUseCase buscarSessoesAtivasUseCase;
    private final RevogarTodasSessoesUseCase revogarTodasSessoesUseCase;

    public UsuarioAuthenticationController(AutenticarUsuarioUseCase autenticarUsuarioUseCase, RevogarSessaoAutenticacaoUseCase revogarSessaoAutenticacaoUseCase, RenovarTokensUseCase renovarTokensUsecase, AlterarSenhaUseCase alterarSenhaUseCase, SolicitarRecuperacaoSenhaUseCase solicitarRecuperacaoSenhaUseCase, RedefinirSenhaUseCase redefinirSenhaUseCase,
    BuscarSessoesAtivasUseCase buscarSessoesAtivasUseCase, RevogarTodasSessoesUseCase revogarTodasSessoesUseCase
    ) {
        this.autenticarUsuarioUseCase = autenticarUsuarioUseCase;
        this.revogarSessaoAutenticacaoUseCase = revogarSessaoAutenticacaoUseCase;
        this.renovarTokensUseCase = renovarTokensUsecase;
        this.alterarSenhaUseCase = alterarSenhaUseCase;
        this.solicitarRecuperacaoSenhaUseCase = solicitarRecuperacaoSenhaUseCase;
        this.redefinirSenhaUseCase = redefinirSenhaUseCase;
        this.buscarSessoesAtivasUseCase = buscarSessoesAtivasUseCase;
        this.revogarTodasSessoesUseCase = revogarTodasSessoesUseCase;
    }

    private TokenResponse toDTO(AutenticarUsuarioOutput output) {
        TokenResponse response = new TokenResponse(
            output.accessToken(),
            output.refreshToken(),
            output.expiresAt()
        );
        return response;
    }

    private SessaoAutenticacaoResponse sessaoDTO(SessaoAutenticacao sessao, boolean sessaoAtual) {
        SessaoAutenticacaoResponse response = new SessaoAutenticacaoResponse(
            sessao.getId(),
            sessao.getCriadaEm(),
            sessao.getUltimoUsoEm(),
            sessao.getExpiraEm(),
            sessaoAtual
        );
        return response;
    }

    private String obterUserAgent(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");

        if (userAgent != null && userAgent.length() > 512) {
            userAgent = userAgent.substring(0, 512);
        }

        return userAgent;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> autenticar(@RequestBody @Valid AutenticarUsuarioRequest request, HttpServletRequest httpRequest) {

        String userAgent = obterUserAgent(httpRequest);

        AutenticarUsuarioInput input = new AutenticarUsuarioInput(
            request.email(),
            request.senha(),
            httpRequest.getRemoteAddr(),
            userAgent
        );

        AutenticarUsuarioOutput output = autenticarUsuarioUseCase.autenticarUsuario(input);

        return ResponseEntity.ok(toDTO(output));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> revogar(@AuthenticationPrincipal Jwt jwt, HttpServletRequest httpRequest) {

        Long usuarioId = Long.parseLong(jwt.getSubject());
        UUID sessaoId = UUID.fromString(jwt.getClaimAsString("sid"));
        String userAgent = obterUserAgent(httpRequest);
        String ipOrigem = httpRequest.getRemoteAddr();


        RevogarSessaoInput input = new RevogarSessaoInput(usuarioId, sessaoId, TipoEventoAutenticacao.LOGOUT, ipOrigem , userAgent);

        revogarSessaoAutenticacaoUseCase.revogarSessao(input);

        return ResponseEntity.noContent().build();    
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> atualizarToken(@RequestBody @Valid RenovarTokensRequest request, HttpServletRequest httpRequest) {
        String userAgent = obterUserAgent(httpRequest);
        String ipOrigem = httpRequest.getRemoteAddr();

        AutenticarUsuarioOutput token = renovarTokensUseCase.renovar(request.refreshToken(), ipOrigem, userAgent);

        return ResponseEntity.ok(toDTO(token));
    }

    @PatchMapping("/senha")
    public ResponseEntity<Void> alterarSenha(@AuthenticationPrincipal Jwt jwt, @RequestBody @Valid AlterarSenhaRequest request, HttpServletRequest httpRequest) {
        String userAgent = obterUserAgent(httpRequest);
        String ipOrigem = httpRequest.getRemoteAddr();
        UUID sessaoAtualId = UUID.fromString(jwt.getClaimAsString("sid"));

        Long usuarioId = Long.parseLong(jwt.getSubject());

        AlterarSenhaInput input = new AlterarSenhaInput(usuarioId, request.senhaAtual(), request.novaSenha(), sessaoAtualId, ipOrigem, userAgent);

        alterarSenhaUseCase.alterarSenha(input);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/recuperacao-senha")
    public ResponseEntity<Void> recuperarSenha(@RequestBody @Valid SolicitarRecuperacaoSenhaRequest request, HttpServletRequest httpRequest) {
        String userAgent = obterUserAgent(httpRequest);
        String ipOrigem = httpRequest.getRemoteAddr();

        solicitarRecuperacaoSenhaUseCase.solicitarRecuperacao(request.email(), ipOrigem, userAgent);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/redefinir-senha")
    public ResponseEntity<Void> redefinirSenha(@RequestBody @Valid RedefinirSenhaRequest request, HttpServletRequest httpRequest) {
        String userAgent = obterUserAgent(httpRequest);
        String ipOrigem = httpRequest.getRemoteAddr();

        RedefinirSenhaInput input = new RedefinirSenhaInput(request.token(), request.novaSenha());

        redefinirSenhaUseCase.redefinirSenha(input, ipOrigem, userAgent);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/sessoes")
    public ResponseEntity<List<SessaoAutenticacaoResponse>> listarSessoesAtivas(@AuthenticationPrincipal Jwt jwt) {
        Long usuarioId = Long.parseLong(jwt.getSubject());
        UUID sessaoAtualId = UUID.fromString(jwt.getClaimAsString("sid"));
        
        List<SessaoAutenticacao> sessoes = buscarSessoesAtivasUseCase.buscarSessoesPorUsuario(usuarioId);

        List<SessaoAutenticacaoResponse> sessoesDTO = sessoes.stream().map(sessao -> sessaoDTO(sessao, sessao.getId().equals(sessaoAtualId))).toList();

        return ResponseEntity.ok(sessoesDTO);
    }

    @DeleteMapping("/sessoes/{sessaoId}")
    public ResponseEntity<Void> revogarSessao(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID sessaoId, HttpServletRequest httpRequest) {
        Long usuarioId = Long.parseLong(jwt.getSubject());
        String userAgent = obterUserAgent(httpRequest);
        String ipOrigem = httpRequest.getRemoteAddr();

        RevogarSessaoInput input = new RevogarSessaoInput(usuarioId, sessaoId, TipoEventoAutenticacao.SESSAO_REVOGADA, ipOrigem , userAgent);

        revogarSessaoAutenticacaoUseCase.revogarSessao(input);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/sessoes")
    public ResponseEntity<Void> revogarTodasSessoes(@AuthenticationPrincipal Jwt jwt, HttpServletRequest httpRequest) {
        Long usuarioId = Long.parseLong(jwt.getSubject());
        String userAgent = obterUserAgent(httpRequest);

        revogarTodasSessoesUseCase.revogarTodasSessoes(usuarioId, httpRequest.getRemoteAddr(), userAgent);

        return ResponseEntity.noContent().build();
    }
}
