package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository;

import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.UsuarioEntity;

public interface AutorizacaoJpaRepository extends JpaRepository<UsuarioEntity, Long>{

    Set<String> buscarRolesPorUsuarioId(Long usuarioId);

    Set<String> buscarPermissoesPorUsuarioId(Long usuarioId);
}
