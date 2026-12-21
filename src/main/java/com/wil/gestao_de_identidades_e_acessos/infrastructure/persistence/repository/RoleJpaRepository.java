package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.RoleEntity;

public interface RoleJpaRepository extends JpaRepository<RoleEntity, Long> {

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    @Query("""
        SELECT role FROM RoleEntity role
        LEFT JOIN FETCH role.permissoes
        """)
    List<RoleEntity> findAllWithPermissoes();

    @Query("""
        SELECT role FROM RoleEntity role
        LEFT JOIN FETCH role.permissoes
        WHERE role.id = :id
        """)
    Optional<RoleEntity> findByIdWithPermissions(@Param("id") Long id);

    Optional<RoleEntity> findByCodigo(String codigo);
}
