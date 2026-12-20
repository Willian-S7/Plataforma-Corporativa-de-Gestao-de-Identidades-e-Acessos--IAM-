package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.adapter;

import org.springframework.stereotype.Repository;

import com.wil.gestao_de_identidades_e_acessos.application.port.EventoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.EventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.EventoAutenticacaoEntity;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper.EventoAutenticacaoMapper;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository.EventoAutenticacaoJpaRepository;

@Repository
public class EventoAutenticacaoAdapter implements EventoAutenticacaoRepository{

    private final EventoAutenticacaoJpaRepository eventoAutenticacaoJpaRepository;
    private final EventoAutenticacaoMapper eventoAutenticacaoMapper;

    public EventoAutenticacaoAdapter(EventoAutenticacaoJpaRepository eventoAutenticacaoJpaRepository, EventoAutenticacaoMapper eventoAutenticacaoMapper) {
        this.eventoAutenticacaoJpaRepository = eventoAutenticacaoJpaRepository;
        this.eventoAutenticacaoMapper = eventoAutenticacaoMapper;
    }

    @Override
    public EventoAutenticacao save(EventoAutenticacao eventoAutenticacao) {

        EventoAutenticacaoEntity entity = eventoAutenticacaoMapper.toEntity(eventoAutenticacao);
        EventoAutenticacaoEntity salvo = eventoAutenticacaoJpaRepository.save(entity);

        return eventoAutenticacaoMapper.toDomain(salvo);
    }

}
