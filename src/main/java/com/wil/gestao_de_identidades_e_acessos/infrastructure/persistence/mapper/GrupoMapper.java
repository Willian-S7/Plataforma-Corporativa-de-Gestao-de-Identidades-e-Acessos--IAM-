package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.GrupoEntity;

@Component
public class GrupoMapper {

    public GrupoEntity toEntity(Grupo grupo) {
        GrupoEntity entity = new GrupoEntity(grupo.getId(), grupo.getNome(), grupo.getDescricao(), grupo.isAtivo(), grupo.getDataCriacao());

        return entity;
    }

    public Grupo toDomain(GrupoEntity grupo) {
        Grupo domain = new Grupo(grupo.getId(), grupo.getNome(), grupo.getDescricao(), grupo.isAtivo(), grupo.getDataCriacao());

        return domain;
    }

}
