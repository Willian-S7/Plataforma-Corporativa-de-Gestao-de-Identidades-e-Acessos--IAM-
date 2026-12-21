package com.wil.gestao_de_identidades_e_acessos.application.port;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.BuscarEventosAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.PaginaOutput;
import com.wil.gestao_de_identidades_e_acessos.domain.model.EventoAutenticacao;

public interface EventoAutenticacaoRepository {

    EventoAutenticacao save(EventoAutenticacao eventoAutenticacao);
    
    PaginaOutput<EventoAutenticacao> buscarEventos(BuscarEventosAutenticacaoInput input);
}
