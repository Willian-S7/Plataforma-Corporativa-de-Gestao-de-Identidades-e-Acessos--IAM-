package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.SessaoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.SessaoInvalidaException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;

import jakarta.transaction.Transactional;

@Service
public class RevogarSessaoAutenticacaoUseCase {

    private final SessaoAutenticacaoRepository sessaoAutenticacaoRepository;

    public RevogarSessaoAutenticacaoUseCase(SessaoAutenticacaoRepository sessaoAutenticacaoRepository) {
        this.sessaoAutenticacaoRepository = sessaoAutenticacaoRepository;
    }
    
    @Transactional
    public void revogarSessao(Long usuarioId, UUID sessaoId) {

        SessaoAutenticacao sessao = sessaoAutenticacaoRepository.findById(sessaoId)
            .orElseThrow(() -> new SessaoInvalidaException("Sessão inválida"));

        if (!sessao.getUsuarioId().equals(usuarioId)) {
            throw new SessaoInvalidaException("Sessão inválida");
        }

        if (sessao.estaRevogada()) {
            return;
        }

        sessao.revogar(Instant.now());

        sessaoAutenticacaoRepository.save(sessao);
    }
}
