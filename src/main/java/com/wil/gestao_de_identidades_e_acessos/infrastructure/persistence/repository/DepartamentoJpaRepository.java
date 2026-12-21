package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.DepartamentoEntity;

public interface DepartamentoJpaRepository extends JpaRepository<DepartamentoEntity, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    Optional<DepartamentoEntity> findByNomeIgnoreCase(String nome);
}
