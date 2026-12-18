package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.util.Set;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.TokenSubject;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.AutenticarUsuarioOutput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.CriarRefreshTokenOutput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.TokenOutput;
import com.wil.gestao_de_identidades_e_acessos.application.port.AutorizacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.TokenGenerator;
import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;

import jakarta.transaction.Transactional;

@Service
public class EmitirTokensUseCase {

    private final TokenGenerator tokenGenerator;
    private final AutorizacaoRepository autorizacaoRepository;
    private final CriarSessaoAutenticacaoUseCase criarSessaoAutenticacaoUseCase;
    private final CriarRefreshTokenUseCase criarRefreshTokenUseCase;

    public EmitirTokensUseCase(TokenGenerator tokenGenerator, AutorizacaoRepository autorizacaoRepository, CriarSessaoAutenticacaoUseCase criarSessaoAutenticacaoUseCase,
            CriarRefreshTokenUseCase criarRefreshTokenUseCase) {
        this.tokenGenerator = tokenGenerator;
        this.autorizacaoRepository = autorizacaoRepository;
        this.criarSessaoAutenticacaoUseCase = criarSessaoAutenticacaoUseCase;
        this.criarRefreshTokenUseCase = criarRefreshTokenUseCase;
    }

    @Transactional
    public AutenticarUsuarioOutput emitir(Long usuarioId) {
        
        Set<String> rolesDadas = autorizacaoRepository.buscarRolesPorUsuarioId(usuarioId
        );

        Set<String> permissoesDadas = autorizacaoRepository.buscarPermissoesPorUsuarioId(usuarioId
        );

        SessaoAutenticacao sessao = criarSessaoAutenticacaoUseCase.criarSessao(usuarioId);

        TokenSubject subject = new TokenSubject(usuarioId, sessao.getId(), sessao.getExpiraEm(), rolesDadas, permissoesDadas
        );

        TokenOutput tokenOutput = tokenGenerator.gerar(subject);

        CriarRefreshTokenOutput refreshToken = criarRefreshTokenUseCase.criarRefreshToken(sessao);
        

        AutenticarUsuarioOutput token = new AutenticarUsuarioOutput(
            tokenOutput.acessToken(),
            refreshToken.refreshToken(), 
            tokenOutput.expiresAt()
        );

        return token;
    }

}
