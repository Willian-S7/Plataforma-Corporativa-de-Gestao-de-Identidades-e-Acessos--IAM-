package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarEventoAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RevogarSessaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.SessaoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.SessaoInvalidaException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;

import jakarta.transaction.Transactional;

@Service
public class RevogarSessaoAutenticacaoUseCase {

    private final SessaoAutenticacaoRepository sessaoAutenticacaoRepository;
    private final RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase;

    public RevogarSessaoAutenticacaoUseCase(SessaoAutenticacaoRepository sessaoAutenticacaoRepository, RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase) {
        this.sessaoAutenticacaoRepository = sessaoAutenticacaoRepository;
        this.registrarEventoAutenticacaoUseCase = registrarEventoAutenticacaoUseCase;
    }
    
    @Transactional
    public void revogarSessao(RevogarSessaoInput input) {

        SessaoAutenticacao sessao = sessaoAutenticacaoRepository.findByIdForUpdate(input.sessaoId())
            .orElseThrow(() -> new SessaoInvalidaException("Sessão inválida"));

        if (!sessao.getUsuarioId().equals(input.usuarioId())) {
            throw new SessaoInvalidaException("Sessão inválida");
        }

        if (sessao.estaRevogada()) {
            return;
        }

        sessao.revogar(Instant.now());

        sessaoAutenticacaoRepository.save(sessao);

        RegistrarEventoAutenticacaoInput evento = new RegistrarEventoAutenticacaoInput(
            input.usuarioId(), input.sessaoId(), input.tipo(), input.ipOrigem(), input.userAgent()
        );

        registrarEventoAutenticacaoUseCase.registrarEvento(evento);
    }
}
