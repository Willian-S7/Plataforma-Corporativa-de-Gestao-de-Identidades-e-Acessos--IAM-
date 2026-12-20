package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.domain.model.EventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.EventoAutenticacaoEntity;

@Component
public class EventoAutenticacaoMapper {

    public EventoAutenticacaoEntity toEntity (EventoAutenticacao domain) {
        EventoAutenticacaoEntity entity = new EventoAutenticacaoEntity(domain.getId(), domain.getUsuarioId(), domain.getSessaoId(), domain.getTipo(), domain.getIpOrigem(), domain.getUserAgent(), domain.getCriadoEm());

        return entity;
    }

    public EventoAutenticacao toDomain(EventoAutenticacaoEntity entity) {
        EventoAutenticacao domain = new EventoAutenticacao(entity.getId(), entity.getUsuarioId(), entity.getSessaoId(), entity.getTipo(), entity.getIpOrigem(), entity.getUserAgent(), entity.getCriadoEm());

        return domain;
    }
}
