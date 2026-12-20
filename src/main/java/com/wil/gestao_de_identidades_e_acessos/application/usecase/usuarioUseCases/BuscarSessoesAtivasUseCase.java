package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.SessaoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;

@Service
public class BuscarSessoesAtivasUseCase {

    private final SessaoAutenticacaoRepository sessaoAutenticacaoRepository;

    public BuscarSessoesAtivasUseCase(SessaoAutenticacaoRepository sessaoAutenticacaoRepository) {
        this.sessaoAutenticacaoRepository = sessaoAutenticacaoRepository;
    }

    public List<SessaoAutenticacao> buscarSessoesPorUsuario(Long usuarioId){
        
        return sessaoAutenticacaoRepository.buscarSessoesAtivasPorUsuario(usuarioId, Instant.now());
    }

}
