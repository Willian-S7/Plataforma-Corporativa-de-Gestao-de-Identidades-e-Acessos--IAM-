package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarEventoAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.SessaoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;

import jakarta.transaction.Transactional;

@Service
public class RevogarTodasSessoesUseCase {

    private final SessaoAutenticacaoRepository sessaoAutenticacaoRepository;
    private final RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase;

    public RevogarTodasSessoesUseCase(SessaoAutenticacaoRepository sessaoAutenticacaoRepository, RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase) {
        this.sessaoAutenticacaoRepository = sessaoAutenticacaoRepository;
        this.registrarEventoAutenticacaoUseCase = registrarEventoAutenticacaoUseCase;
    }

    @Transactional
    public void revogarTodasSessoes(Long usuarioId, String ipOrigem, String userAgent) {
        int numRevogados = sessaoAutenticacaoRepository.revogarSessoesAtivasPorUsuario(usuarioId, Instant.now());

        if(numRevogados > 0) {
            
            RegistrarEventoAutenticacaoInput input = new RegistrarEventoAutenticacaoInput(
                usuarioId, null, TipoEventoAutenticacao.TODAS_SESSOES_REVOGADAS, ipOrigem, userAgent);
            registrarEventoAutenticacaoUseCase.registrarEvento(input);
        }
    }
}
