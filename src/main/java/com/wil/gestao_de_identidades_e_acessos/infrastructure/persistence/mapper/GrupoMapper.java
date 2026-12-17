package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.GrupoEntity;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.RoleEntity;

@Component
public class GrupoMapper {

    private final RoleMapper roleMapper;

    public GrupoMapper(RoleMapper roleMapper){
        this.roleMapper = roleMapper;
    }

    public GrupoEntity toEntity(Grupo grupo) {
        Set<RoleEntity> roles = grupo.getRoles().stream().map(role -> roleMapper.toEntity(role)).collect(Collectors.toSet());
        GrupoEntity entity = new GrupoEntity(grupo.getId(), grupo.getNome(), grupo.getDescricao(), grupo.isAtivo(), grupo.getDataCriacao(), roles);

        return entity;
    }

    public Grupo toDomain(GrupoEntity grupo) {
        Grupo domain = new Grupo();

        Set<Role> roles = grupo.getRoles().stream().map(role -> roleMapper.toDomain(role)).collect(Collectors.toSet());

        domain.setId(grupo.getId());
        domain.setNome(grupo.getNome());
        domain.setDescricao(grupo.getDescricao());
        domain.setAtivo(grupo.isAtivo());
        domain.setDataCriacao(grupo.getDataCriacao());
        domain.setRoles(roles);

        return domain;
    }

}
