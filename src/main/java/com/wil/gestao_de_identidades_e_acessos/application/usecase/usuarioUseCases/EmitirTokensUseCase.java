package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.util.Set;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarEventoAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.TokenSubject;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.AutenticarUsuarioOutput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.CriarRefreshTokenOutput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.TokenOutput;
import com.wil.gestao_de_identidades_e_acessos.application.port.AutorizacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.TokenGenerator;
import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.CredenciaisInvalidasException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioNotFoundException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

import jakarta.transaction.Transactional;

@Service
public class EmitirTokensUseCase {

    private final TokenGenerator tokenGenerator;
    private final AutorizacaoRepository autorizacaoRepository;
    private final CriarSessaoAutenticacaoUseCase criarSessaoAutenticacaoUseCase;
    private final CriarRefreshTokenUseCase criarRefreshTokenUseCase;
    private final RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase;
    private final UsuarioRepository usuarioRepository;

    public EmitirTokensUseCase(TokenGenerator tokenGenerator, AutorizacaoRepository autorizacaoRepository, CriarSessaoAutenticacaoUseCase criarSessaoAutenticacaoUseCase,
            CriarRefreshTokenUseCase criarRefreshTokenUseCase, RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase, UsuarioRepository usuarioRepository) {
        this.tokenGenerator = tokenGenerator;
        this.autorizacaoRepository = autorizacaoRepository;
        this.criarSessaoAutenticacaoUseCase = criarSessaoAutenticacaoUseCase;
        this.criarRefreshTokenUseCase = criarRefreshTokenUseCase;
        this.registrarEventoAutenticacaoUseCase = registrarEventoAutenticacaoUseCase;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public AutenticarUsuarioOutput emitir(Long usuarioId, String ipOrigem, String userAgent, String senhaHashValidada) {
       
        Usuario usuarioUpdate = usuarioRepository.findByIdForUpdate(usuarioId)
                .orElseThrow(() -> new UsuarioNotFoundException("Usuário não encontrado"));

        if (usuarioUpdate.getStatus() != StatusUsuario.ATIVO) {
            throw new CredenciaisInvalidasException("Email ou senha inválidos");
        }

        if (!usuarioUpdate.getSenhaHash().equals(senhaHashValidada)) {
            throw new CredenciaisInvalidasException("Email ou senha inválidos");
        }
         
        Set<String> rolesDadas = autorizacaoRepository.buscarRolesPorUsuarioId(usuarioId
        );

        Set<String> permissoesDadas = autorizacaoRepository.buscarPermissoesPorUsuarioId(usuarioId
        );

        SessaoAutenticacao sessao = criarSessaoAutenticacaoUseCase.criarSessao(usuarioId);

        TokenSubject subject = new TokenSubject(usuarioUpdate.getId(), sessao.getId(), sessao.getExpiraEm(), rolesDadas, permissoesDadas
        );

        TokenOutput tokenOutput = tokenGenerator.gerar(subject);

        CriarRefreshTokenOutput refreshToken = criarRefreshTokenUseCase.criarRefreshToken(sessao);
        

        AutenticarUsuarioOutput token = new AutenticarUsuarioOutput(
            tokenOutput.acessToken(),
            refreshToken.refreshToken(), 
            tokenOutput.expiresAt()
        );

        RegistrarEventoAutenticacaoInput evento = new RegistrarEventoAutenticacaoInput(usuarioUpdate.getId(), sessao.getId(),TipoEventoAutenticacao.LOGIN_SUCESSO ,ipOrigem, userAgent);

        registrarEventoAutenticacaoUseCase.registrarEvento(evento);

        return token;
    }

}
