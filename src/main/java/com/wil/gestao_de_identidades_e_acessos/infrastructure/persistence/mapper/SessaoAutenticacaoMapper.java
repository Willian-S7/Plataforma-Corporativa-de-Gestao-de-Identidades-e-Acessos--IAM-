package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.SessaoAutenticacaoEntity;

@Component
public class SessaoAutenticacaoMapper {

    public SessaoAutenticacaoEntity toEntity(SessaoAutenticacao sessao) {
        SessaoAutenticacaoEntity entity = new SessaoAutenticacaoEntity(sessao.getId(), sessao.getUsuarioId(), sessao.getCriadaEm(), sessao.getUltimoUsoEm(), sessao.getExpiraEm(), sessao.getRevogadaEm());
        return entity;
    }

    public SessaoAutenticacao toDomain(SessaoAutenticacaoEntity entity) {
        SessaoAutenticacao domain = new SessaoAutenticacao(entity.getId(), entity.getUsuarioId(), entity.getCriadaEm(), entity.getUltimoUsoEm(), entity.getExpiraEm(), entity.getRevogadaEm());

        return domain;
    }
}
