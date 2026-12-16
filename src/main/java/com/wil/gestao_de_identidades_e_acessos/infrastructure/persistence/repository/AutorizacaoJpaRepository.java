package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository;

import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AutorizacaoJpaRepository extends JpaRepository{

    Set<String> buscarRolesPorUsuarioId(Long usuarioId);

    Set<String> buscarPermissoesPorUsuarioId(Long usuarioId);

}
