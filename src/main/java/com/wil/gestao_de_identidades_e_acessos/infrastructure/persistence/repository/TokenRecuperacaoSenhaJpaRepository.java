package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.TokenRecuperacaoSenhaEntity;

import jakarta.persistence.LockModeType;

public interface TokenRecuperacaoSenhaJpaRepository extends JpaRepository<TokenRecuperacaoSenhaEntity, UUID>{

    @Query("""
        SELECT token.usuarioId FROM TokenRecuperacaoSenhaEntity token
        WHERE token.tokenHash = :tokenHash
        """)
    Optional<Long> buscarUsuarioIdPorTokenHash(@Param("tokenHash") String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT token FROM TokenRecuperacaoSenhaEntity token
        WHERE token.tokenHash = :tokenHash
        """)
    Optional<TokenRecuperacaoSenhaEntity> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

    @Modifying
    @Query("""
        UPDATE TokenRecuperacaoSenhaEntity token
        SET token.revogadoEm = :agora
        WHERE token.usuarioId = :usuarioId
        AND token.utilizadoEm  IS NULL
        AND token.revogadoEm is NULL
        AND token.expiraEm > :agora
        """)
    int revogarTokensAtivosPorUsuario(@Param("usuarioId") Long usuarioId, @Param("agora") Instant agora);
}
