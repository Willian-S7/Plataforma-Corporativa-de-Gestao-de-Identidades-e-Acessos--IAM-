package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.GrupoEntity;

public interface GrupoJpaRepository extends JpaRepository<GrupoEntity, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
