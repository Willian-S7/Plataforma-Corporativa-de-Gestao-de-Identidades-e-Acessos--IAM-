package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.GrupoEntity;

public interface GrupoJpaRepository extends JpaRepository<GrupoEntity, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    @Query("""
        SELECT DISTINCT grupo FROM GrupoEntity grupo
        LEFT JOIN FETCH grupo.roles role
        LEFT JOIN FETCH role.permissoes
        """)
    List<GrupoEntity> findAllWithRolesAndPermissions();

    @Query("""
        SELECT DISTINCT grupo FROM GrupoEntity grupo
        LEFT JOIN FETCH grupo.roles role
        LEFT JOIN FETCH role.permissoes
        WHERE grupo.id = :id
        """)
    Optional<GrupoEntity> findByIdWithRolesAndPermissions(@Param("id") Long id);

    @EntityGraph(attributePaths = {"roles", "roles.permissoes"})
    Optional<GrupoEntity> findByNomeIgnoreCase(String nome);
}
