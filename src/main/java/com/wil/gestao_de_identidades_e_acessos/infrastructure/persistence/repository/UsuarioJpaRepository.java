package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.UsuarioEntity;

import jakarta.persistence.LockModeType;

public interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, Long> {

    Optional<UsuarioEntity> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT usu FROM UsuarioEntity usu WHERE usu.id = :id")
    Optional<UsuarioEntity> findByIdForUpdate(@Param("id") Long id);

    @Query("""
        SELECT DISTINCT usuario FROM UsuarioEntity usuario
        LEFT JOIN FETCH usuario.grupos grupo
        LEFT JOIN FETCH grupo.roles role
        LEFT JOIN FETCH role.permissoes
        WHERE usuario.id = :id""")
    Optional<UsuarioEntity> findByIdWithGroups(@Param("id") Long id);

    boolean existsByIdAndGruposId(Long usuarioId, Long grupoId);    
}
