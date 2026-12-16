package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.UUID;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "refresh_token")
public class RefreshTokenEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "sessao_id", nullable = false)
    private UUID sessaoId;

    @Column(name = "token_hash", nullable = false)
    private String tokenHash;

    @Column(name = "emitido_em", nullable = false)
    private Instant emitidoEm;

    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;

    @Column(name = "utilizado_em")
    private Instant utilizadoEm;

    @Column(name = "substituido_por")
    private UUID substituidoPor;

    public UUID getId() {
        return id;
    }
    public UUID getSessaoId() {
        return sessaoId;
    }
    public String getTokenHash() {
        return tokenHash;
    }
    public Instant getEmitidoEm() {
        return emitidoEm;
    }
    public Instant getExpiraEm() {
        return expiraEm;
    }
    public Instant getUtilizadoEm() {
        return utilizadoEm;
    }
    public UUID getSubstituidoPor() {
        return substituidoPor;
    }

    public RefreshTokenEntity(UUID id, UUID sessaoId, String tokenHash, Instant emitidoEm, Instant expiraEm, Instant utilizadoEm, UUID substituidoPor) {

        this.id = id;
        this.sessaoId = sessaoId;
        this.tokenHash = tokenHash;
        this.emitidoEm = emitidoEm;
        this.expiraEm = expiraEm;
        this.utilizadoEm = utilizadoEm;
        this.substituidoPor = substituidoPor;
    }

    protected RefreshTokenEntity() {
    }
}
