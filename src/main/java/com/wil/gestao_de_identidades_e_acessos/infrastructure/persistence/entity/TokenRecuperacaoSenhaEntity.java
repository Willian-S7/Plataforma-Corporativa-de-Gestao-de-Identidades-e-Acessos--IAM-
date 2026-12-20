package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "token_recuperacao_senha")
public class TokenRecuperacaoSenhaEntity {

    @Id
    private UUID id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "token_hash", nullable = false, unique = true, length = 100)
    private String tokenHash;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;

    @Column(name = "utilizado_em")
    private Instant utilizadoEm;

    @Column(name = "revogado_em")
    private Instant revogadoEm;

    public UUID getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getExpiraEm() {
        return expiraEm;
    }

    public Instant getUtilizadoEm() {
        return utilizadoEm;
    }

    public Instant getRevogadoEm() {
        return revogadoEm;
    }

    public TokenRecuperacaoSenhaEntity(UUID id, Long usuarioId, String tokenHash, Instant criadoEm, Instant expiraEm, Instant utilizadoEm, Instant revogadoEm) {

        this.id = id;
        this.usuarioId = usuarioId;
        this.tokenHash = tokenHash;
        this.criadoEm = criadoEm;
        this.expiraEm = expiraEm;
        this.utilizadoEm = utilizadoEm;
        this.revogadoEm = revogadoEm;
    }

    protected TokenRecuperacaoSenhaEntity(){
    }
}
