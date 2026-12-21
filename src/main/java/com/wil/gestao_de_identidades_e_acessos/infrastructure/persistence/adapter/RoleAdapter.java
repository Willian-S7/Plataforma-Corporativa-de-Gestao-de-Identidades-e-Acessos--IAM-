package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.wil.gestao_de_identidades_e_acessos.application.port.RoleRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.RoleEntity;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper.RoleMapper;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository.RoleJpaRepository;

@Repository
public class RoleAdapter implements RoleRepository{

    private final RoleMapper roleMapper;
    private final RoleJpaRepository roleJpaRepository;

    public RoleAdapter(RoleMapper roleMapper, RoleJpaRepository roleJpaRepository) {
        this.roleMapper = roleMapper;
        this.roleJpaRepository = roleJpaRepository;
    }

    @Override
    public Role save(Role role) {
        RoleEntity entity = roleMapper.toEntity(role);
        RoleEntity salvo = roleJpaRepository.save(entity);

        return roleMapper.toDomain(salvo);
    }

    @Override
    public Optional<Role> findByIdWithPermissions(Long id) {
        return roleJpaRepository.findByIdWithPermissions(id).map(role -> roleMapper.toDomain(role));
    }

    @Override
    public boolean existsByCodigo(String codigo) {
        return roleJpaRepository.existsByCodigo(codigo);
    }

    @Override
    public boolean existsByCodigoAndIdNot(String codigo, Long id) {
        return roleJpaRepository.existsByCodigoAndIdNot(codigo, id);
    }

    @Override
    public List<Role> findAllWithPermissoes() {
        return roleJpaRepository.findAllWithPermissoes().stream().map(role -> roleMapper.toDomain(role)).toList();
    }

    @Override
    public Optional<Role> findByCodigo(String codigo) {
        return roleJpaRepository.findByCodigo(codigo).map(role -> roleMapper.toDomain(role));
    }
}
