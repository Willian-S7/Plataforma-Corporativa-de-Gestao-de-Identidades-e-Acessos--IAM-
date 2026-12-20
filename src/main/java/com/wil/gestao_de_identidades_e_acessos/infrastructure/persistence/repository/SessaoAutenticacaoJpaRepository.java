package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.SessaoAutenticacaoEntity;

import jakarta.persistence.LockModeType;

public interface SessaoAutenticacaoJpaRepository extends JpaRepository<SessaoAutenticacaoEntity, UUID>{

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT sessao FROM SessaoAutenticacaoEntity sessao WHERE sessao.id = :id")
    Optional<SessaoAutenticacaoEntity> findByIdForUpdate(@Param("id") UUID idSessao);

    @Modifying
    @Query("""
        UPDATE SessaoAutenticacaoEntity sessao
        SET sessao.revogadaEm = :agora
        WHERE sessao.usuarioId = :id
        AND sessao.revogadaEm IS NULL
        AND sessao.expiraEm > :agora
        """)
    int revogarSessoesAtivasPorUsuario(@Param("id") Long usuarioId, @Param("agora") Instant agora);

    @Query("SELECT sessao.usuarioId FROM SessaoAutenticacaoEntity sessao WHERE sessao.id = :sessaoId")
    Optional<Long> buscarUsuarioIdPorSessaoId(@Param("sessaoId") UUID sessaoId);

    @Query("""
        SELECT sessao 
        FROM SessaoAutenticacaoEntity sessao 
        WHERE sessao.usuarioId :usuarioId 
        AND sessao.revogadaEm IS NULL
        AND sessao.expiraEm > :agora
        ORDER BY sessao.ultimoUsoEm DESC
        """)
    List<SessaoAutenticacao> buscarSessoesAtivasPorUsuario(@Param("id") Long usuarioId, @Param("agora") Instant agora);
}
