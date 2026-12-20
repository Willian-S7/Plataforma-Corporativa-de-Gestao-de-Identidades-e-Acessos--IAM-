package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Instant;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarEventoAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.TokenSubject;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.AutenticarUsuarioOutput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.CriarRefreshTokenOutput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.TokenOutput;
import com.wil.gestao_de_identidades_e_acessos.application.port.AutorizacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.OpaqueTokenHasher;
import com.wil.gestao_de_identidades_e_acessos.application.port.RefreshTokenRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.SessaoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.TokenGenerator;
import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioNotFoundException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.RefreshTokenInvalidoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.RefreshTokenReutilizadoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.SessaoInvalidaException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.RefreshToken;
import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

import jakarta.transaction.Transactional;

@Service
public class RenovarTokensUseCase {

    private final RefreshTokenRepository refreshTokenRepository;
    private final OpaqueTokenHasher refreshTokenHasher;
    private final SessaoAutenticacaoRepository sessaoAutenticacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AutorizacaoRepository autorizacaoRepository;
    private final TokenGenerator tokenGenerator;
    private final CriarRefreshTokenUseCase criarRefreshTokenUseCase;
    private final RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase;

    public RenovarTokensUseCase(RefreshTokenRepository refreshTokenRepository, 
        OpaqueTokenHasher refreshTokenHasher,
        SessaoAutenticacaoRepository sessaoAutenticacaoRepository, 
        UsuarioRepository usuarioRepository,
        AutorizacaoRepository autorizacaoRepository, 
        TokenGenerator tokenGenerator,
        CriarRefreshTokenUseCase criarRefreshTokenUseCase,
        RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenHasher = refreshTokenHasher;
        this.sessaoAutenticacaoRepository = sessaoAutenticacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.autorizacaoRepository = autorizacaoRepository;
        this.tokenGenerator = tokenGenerator;
        this.criarRefreshTokenUseCase = criarRefreshTokenUseCase;
        this.registrarEventoAutenticacaoUseCase = registrarEventoAutenticacaoUseCase;
    }

    @Transactional(dontRollbackOn = RefreshTokenReutilizadoException.class)
    public AutenticarUsuarioOutput renovar(String refreshToken, String ipOrigem, String userAgent) {

        String hash = refreshTokenHasher.gerarHash(refreshToken);

        RefreshToken token = refreshTokenRepository.findByTokenHashForUpdate(hash)
                .orElseThrow(() -> new RefreshTokenInvalidoException("Token não encontrado"));
        
        Long usuarioId = sessaoAutenticacaoRepository.buscarUsuarioIdPorSessaoId(token.getSessaoId()).orElseThrow(() -> new SessaoInvalidaException("Sessão inválida"));

        Usuario usuario = usuarioRepository.findByIdForUpdate(usuarioId).orElseThrow(() -> new UsuarioNotFoundException("Usuário não encontrado"));

        SessaoAutenticacao sessao = sessaoAutenticacaoRepository.findByIdForUpdate(token.getSessaoId()).orElseThrow(() -> new SessaoInvalidaException("Sessão inválida"));

        if (!sessao.getUsuarioId().equals(usuarioId)) {
            throw new SessaoInvalidaException("Sessão inválida");
        }

        if(token.jaUtilizado() || token.foiSubstituido()) {

            if (!sessao.estaRevogada()){
                sessao.revogar(Instant.now());
                sessaoAutenticacaoRepository.save(sessao);
            }

            RegistrarEventoAutenticacaoInput inputReutilizado = new RegistrarEventoAutenticacaoInput(
            usuario.getId(), sessao.getId(), TipoEventoAutenticacao.REFRESH_TOKEN_REUTILIZADO, ipOrigem, userAgent);

            registrarEventoAutenticacaoUseCase.registrarEvento(inputReutilizado);

            throw new RefreshTokenReutilizadoException("Refresh token reutilizado");
        }

        if (token.estaExpirada(Instant.now())){
            throw new RefreshTokenInvalidoException("Token expirado");
        }
        
        if(!sessao.estaAtiva(Instant.now())) {
            throw new SessaoInvalidaException("Sessão inativa");
        }

        if(usuario.getStatus() != StatusUsuario.ATIVO) {
            throw new UsuarioInativoException("Usuario não ativo");
        }

        Set<String> roles = autorizacaoRepository.buscarRolesPorUsuarioId(usuario.getId());

        Set<String> permissoes = autorizacaoRepository.buscarPermissoesPorUsuarioId(usuario.getId());

        TokenSubject subject = new TokenSubject(usuario.getId(), sessao.getId(), sessao.getExpiraEm(), roles, permissoes);
        
        TokenOutput tokenOutput = tokenGenerator.gerar(subject);

        CriarRefreshTokenOutput refreshTokenOutput = criarRefreshTokenUseCase.criarRefreshToken(sessao);

        token.registrarUtilizacao(Instant.now());
        token.registrarSubstituicao(refreshTokenOutput.id());
        
        sessao.registrarUso(Instant.now());

        refreshTokenRepository.save(token);
        sessaoAutenticacaoRepository.save(sessao);

        AutenticarUsuarioOutput tokenRenovado = new AutenticarUsuarioOutput(
            tokenOutput.acessToken(),
            refreshTokenOutput.refreshToken(),
            tokenOutput.expiresAt()
        );

        RegistrarEventoAutenticacaoInput inputRenovado = new RegistrarEventoAutenticacaoInput(
            usuario.getId(), sessao.getId(), TipoEventoAutenticacao.TOKEN_RENOVADO, ipOrigem, userAgent);

        registrarEventoAutenticacaoUseCase.registrarEvento(inputRenovado);

        return tokenRenovado;
    }
}
