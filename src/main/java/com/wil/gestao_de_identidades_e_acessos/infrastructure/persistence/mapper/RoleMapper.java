package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper;

import java.util.HashSet;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.RoleEntity;

@Component
public class RoleMapper {

    public RoleEntity toEntity(Role role) {
        RoleEntity entity = new RoleEntity();
        entity.setId(role.getId());
        entity.setNome(role.getNome());
        entity.setDescricao(role.getDescricao());
        entity.setCodigo(role.getCodigo());
        entity.setDataCriacao(role.getDataCriacao());
        entity.setAtivo(role.isAtivo());
        entity.setPermissoes(new HashSet<>(role.getPermissoes()));

        return entity;
    }

    public Role toDomain(RoleEntity entity) {
        Role domain = new Role();
        domain.setId(entity.getId());
        domain.setNome(entity.getNome());
        domain.setDescricao(entity.getDescricao());
        domain.setCodigo(entity.getCodigo());
        domain.setDataCriacao(entity.getDataCriacao());
        domain.setAtivo(entity.isAtivo());
        domain.setPermissoes(new HashSet<>(entity.getPermissoes()));

        return domain;
    }
}
