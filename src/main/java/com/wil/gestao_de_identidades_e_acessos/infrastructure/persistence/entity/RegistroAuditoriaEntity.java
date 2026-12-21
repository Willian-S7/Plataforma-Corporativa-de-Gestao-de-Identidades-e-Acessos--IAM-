package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.AcaoAuditoria;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.RecursoAuditoria;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "registro_auditoria")
public class RegistroAuditoriaEntity {

    @Id
    private UUID id;

    @Column(name = "usuario_responsavel_id")
    private Long usuarioResponsavelId;

    @Enumerated(EnumType.STRING)
    @Column(name = "recurso", length = 60, nullable = false)
    private RecursoAuditoria recurso;

    @Column(name = "recurso_id", nullable = false, length = 100)
    private String recursoId;

    @Enumerated(EnumType.STRING)
    @Column(name = "acao", nullable = false, length = 60)
    private AcaoAuditoria acao;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "dados_anteriores", columnDefinition = "jsonb")
    private Map<String, Object> dadosAnteriores;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "dados_novos", columnDefinition = "jsonb")
    private Map<String, Object> dadosNovos;

    @Column(name = "ip_origem", length = 45)
    private String ipOrigem;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    public UUID getId() {
        return id;
    }

    public Long getUsuarioResponsavelId() {
        return usuarioResponsavelId;
    }

    public RecursoAuditoria getRecurso() {
        return recurso;
    }

    public String getRecursoId() {
        return recursoId;
    }

    public AcaoAuditoria getAcao() {
        return acao;
    }

    public Map<String, Object> getDadosAnteriores() {
        return dadosAnteriores;
    }

    public Map<String, Object> getDadosNovos() {
        return dadosNovos;
    }

    public String getIpOrigem() {
        return ipOrigem;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public RegistroAuditoriaEntity(UUID id, Long usuarioResponsavelId, RecursoAuditoria recurso, String recursoId,
            AcaoAuditoria acao, Map<String, Object> dadosAnteriores, Map<String, Object> dadosNovos, String ipOrigem,
            Instant criadoEm) {
        this.id = id;
        this.usuarioResponsavelId = usuarioResponsavelId;
        this.recurso = recurso;
        this.recursoId = recursoId;
        this.acao = acao;
        this.dadosAnteriores = dadosAnteriores;
        this.dadosNovos = dadosNovos;
        this.ipOrigem = ipOrigem;
        this.criadoEm = criadoEm;
    }

    protected  RegistroAuditoriaEntity() {
    }
}
