package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.BuscarEventosAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.PaginaOutput;
import com.wil.gestao_de_identidades_e_acessos.application.port.EventoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.observabilidadeException.FiltroEventoAutenticacaoInvalidoException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.EventoAutenticacao;

@Service
public class BuscarEventosAutenticacaoUseCase {

    private final EventoAutenticacaoRepository eventoAutenticacaoRepository;

    public BuscarEventosAutenticacaoUseCase(EventoAutenticacaoRepository eventoAutenticacaoRepository) {
        this.eventoAutenticacaoRepository = eventoAutenticacaoRepository;
    }

    public PaginaOutput<EventoAutenticacao> buscarEventos(BuscarEventosAutenticacaoInput input) {
        if(input.page() < 0){
            throw new FiltroEventoAutenticacaoInvalidoException("Página inválida");
        }

        if(input.size() < 1 || input.size() > 100) {
            throw new FiltroEventoAutenticacaoInvalidoException("Tamanho de página inválido");
        }

        if (input.dataInicio() != null && input.dataFim() != null && input.dataInicio().isAfter(input.dataFim())) {
           throw new FiltroEventoAutenticacaoInvalidoException("Período inválido"); 
        }
        
        if (input.usuarioId() != null && input.usuarioId() <= 0) {
            throw new FiltroEventoAutenticacaoInvalidoException("Identificador de usuário inválido");
        }

        return eventoAutenticacaoRepository.buscarEventos(input);
    }
}
