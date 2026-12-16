package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.SessaoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;

import jakarta.transaction.Transactional;

@Service
public class CriarSessaoAutenticacaoUseCase {

    private final SessaoAutenticacaoRepository sessaoAutenticacaoRepository;

    private final Duration duracaoSessao;

    public CriarSessaoAutenticacaoUseCase (SessaoAutenticacaoRepository sessaoAutenticacaoRepository, @Value("${iam.sessao.ttl}") Duration duracaoSessao) {
        this.sessaoAutenticacaoRepository = sessaoAutenticacaoRepository;
        this.duracaoSessao = duracaoSessao;
    }

    @Transactional
    public SessaoAutenticacao criarSessao(Long usuarioId) {

        Instant agora = Instant.now();

        UUID idSessao = UUID.randomUUID();

        SessaoAutenticacao sessao = new SessaoAutenticacao(idSessao, usuarioId, agora, agora, agora.plus(duracaoSessao));

        return sessaoAutenticacaoRepository.save(sessao);

    }

}
