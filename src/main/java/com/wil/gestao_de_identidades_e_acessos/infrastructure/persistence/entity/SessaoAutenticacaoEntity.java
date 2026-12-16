package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sessao_autenticacao")
public class SessaoAutenticacaoEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column (name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "criada_em", nullable = false)
    private Instant criadaEm;

    @Column(name = "ultimo_uso_em", nullable = false)
    private Instant ultimoUsoEm;

    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;

    @Column(name = "revogada_em")
    private Instant revogadaEm;

    public UUID getId() {
        return id;
    }
    public Long getUsuarioId() {
        return usuarioId;
    }
    public Instant getCriadaEm() {
        return criadaEm;
    }
    public Instant getUltimoUsoEm() {
        return ultimoUsoEm;
    }
    public Instant getExpiraEm() {
        return expiraEm;
    }
    public Instant getRevogadaEm() {
        return revogadaEm;
    }

    public SessaoAutenticacaoEntity(UUID id, Long usuarioId, Instant criadaEm, Instant ultimoUsoEm, Instant expiraEm, Instant revogadaEm) {

        this.id = id;
        this.usuarioId = usuarioId;
        this.criadaEm = criadaEm;
        this.ultimoUsoEm = ultimoUsoEm;
        this.expiraEm = expiraEm;
        this.revogadaEm = revogadaEm;
    }
    
    protected SessaoAutenticacaoEntity() {      
    }

}