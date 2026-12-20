package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarEventoAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.EventoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.EventoAutenticacao;

@Service
public class RegistrarEventoAutenticacaoUseCase {

    private final EventoAutenticacaoRepository eventoAutenticacaoRepository;

    public RegistrarEventoAutenticacaoUseCase(EventoAutenticacaoRepository eventoAutenticacaoRepository) {
        this.eventoAutenticacaoRepository = eventoAutenticacaoRepository;
    }
    
    public void registrarEvento(RegistrarEventoAutenticacaoInput input) {

        UUID id = UUID.randomUUID();
        Instant agora = Instant.now();

        EventoAutenticacao evento = new EventoAutenticacao(id, input.usuarioId(), input.sessaoId(), input.tipo(), input.ipOrigem(), input.userAgent(), agora);

        eventoAutenticacaoRepository.save(evento);
    }
}
