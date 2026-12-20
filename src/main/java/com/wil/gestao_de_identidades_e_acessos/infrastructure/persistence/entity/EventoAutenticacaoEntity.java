package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.UUID;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "evento_autenticacao")
public class EventoAutenticacaoEntity {

    @Id
    private UUID id;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "sessao_id")
    private UUID sessaoId;

    @Column(name = "tipo", length = 60, nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoEventoAutenticacao tipo;

    @Column(name = "ip_origem", length = 45)
    private String ipOrigem;

    @Column(name = "user_agent", length = 512)
    private String userAgent;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;
    
    public UUID getId() {
        return id;
    }
    public Long getUsuarioId() {
        return usuarioId;
    }
    public UUID getSessaoId() {
        return sessaoId;
    }
    public TipoEventoAutenticacao getTipo() {
        return tipo;
    }
    public String getIpOrigem() {
        return ipOrigem;
    }
    public String getUserAgent() {
        return userAgent;
    }
    public Instant getCriadoEm() {
        return criadoEm;
    }
    
    public EventoAutenticacaoEntity(UUID id, Long usuarioId, UUID sessaoId, TipoEventoAutenticacao tipo, String ipOrigem, String userAgent, Instant criadoEm) {

        this.id = id;
        this.usuarioId = usuarioId;
        this.sessaoId = sessaoId;
        this.tipo = tipo;
        this.ipOrigem = ipOrigem;
        this.userAgent = userAgent;
        this.criadoEm = criadoEm;
    }
    protected EventoAutenticacaoEntity() {
    }

    
}
