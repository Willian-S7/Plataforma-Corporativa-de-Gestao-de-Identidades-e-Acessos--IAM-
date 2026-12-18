package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.SessaoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;

@Service
public class ValidarSessaoAutenticacaoUseCase {

    private final SessaoAutenticacaoRepository sessaoAutenticacaoRepository;

    public ValidarSessaoAutenticacaoUseCase(SessaoAutenticacaoRepository sessaoAutenticacaoRepository) {
        this.sessaoAutenticacaoRepository = sessaoAutenticacaoRepository;
    }

    public boolean validarSessao(Long usuarioId, UUID sessaoId) {

        SessaoAutenticacao sessaoAutenticacao = sessaoAutenticacaoRepository.findById(sessaoId).orElse(null);
        
        if (sessaoAutenticacao == null) {
            return false;
        }

        if(!sessaoAutenticacao.estaAtiva(Instant.now())){
            return false;
        }

        return sessaoAutenticacao.getUsuarioId().equals(usuarioId);
    }
}
