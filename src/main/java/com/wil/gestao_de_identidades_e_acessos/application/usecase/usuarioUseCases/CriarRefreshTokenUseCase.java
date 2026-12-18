package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.output.CriarRefreshTokenOutput;
import com.wil.gestao_de_identidades_e_acessos.application.port.RefreshTokenGenerator;
import com.wil.gestao_de_identidades_e_acessos.application.port.RefreshTokenHasher;
import com.wil.gestao_de_identidades_e_acessos.application.port.RefreshTokenRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.SessaoInvalidaException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.RefreshToken;
import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;

import jakarta.transaction.Transactional;

@Service
public class CriarRefreshTokenUseCase {

    private final RefreshTokenGenerator refreshTokenGenerator;
    private final RefreshTokenHasher refreshTokenHasher;
    private final RefreshTokenRepository refreshTokenRepository;
    private final Duration duracaoRefreshToken;

    public CriarRefreshTokenUseCase (RefreshTokenGenerator refreshTokenGenerator,
        RefreshTokenHasher refreshTokenHasher,
        RefreshTokenRepository refreshTokenRepository,
        @Value("${iam.refresh-token.ttl}") Duration duracaoRefreshToken) {
        this.refreshTokenGenerator = refreshTokenGenerator;
        this.refreshTokenHasher = refreshTokenHasher;
        this.refreshTokenRepository = refreshTokenRepository;
        this.duracaoRefreshToken = duracaoRefreshToken;
    }

    @Transactional
    public CriarRefreshTokenOutput criarRefreshToken(SessaoAutenticacao sessao) {
        Instant agora = Instant.now();

        if(!sessao.estaAtiva(agora)){
            throw new SessaoInvalidaException("Sessão inativa");
        }

        Instant expiracao = agora.plus(duracaoRefreshToken);

        if (expiracao.isAfter(sessao.getExpiraEm())) {
            expiracao = sessao.getExpiraEm();
        }

        UUID idRefreshToken = UUID.randomUUID();

        String token = refreshTokenGenerator.gerar();

        String tokenHash = refreshTokenHasher.gerarHash(token);

        RefreshToken refreshToken = new RefreshToken(idRefreshToken, sessao.getId(), tokenHash, agora, expiracao);

        refreshTokenRepository.save(refreshToken);
        return new CriarRefreshTokenOutput(idRefreshToken, token);
    }

}
