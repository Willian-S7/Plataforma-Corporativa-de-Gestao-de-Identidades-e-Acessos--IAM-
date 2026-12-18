package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository;

import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.Permissao;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.UsuarioEntity;

public interface AutorizacaoJpaRepository extends JpaRepository<UsuarioEntity, Long>{

    @Query("""
        SELECT DISTINCT role.codigo 
        FROM UsuarioEntity usuario
        JOIN usuario.grupos grupo
        JOIN grupo.roles role
        WHERE usuario.id = :usuarioId 
        AND usuario.status = ATIVO
        AND grupo.ativo = true 
        AND role.ativo = true
        """)
    Set<String> buscarRolesPorUsuarioId(@Param("usuarioId") Long usuarioId);

    @Query("""
        SELECT DISTINCT permissao
        FROM UsuarioEntity usuario
        JOIN usuario.grupos grupo  
        JOIN grupo.roles role
        JOIN role.permissoes permissao
        WHERE usuario.id = :usuarioId  
        AND usuario.status = ATIVO
        AND grupo.ativo = true 
        AND role.ativo = true
        """)
    Set<Permissao> buscarPermissoesPorUsuarioId(@Param("usuarioId") Long usuarioId);
}
