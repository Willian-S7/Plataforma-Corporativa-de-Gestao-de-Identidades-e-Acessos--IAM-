package com.wil.gestao_de_identidades_e_acessos.domain.model;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.AcaoAuditoria;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.RecursoAuditoria;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.observabilidadeException.RegistroAuditoriaInvalidoException;

public class RegistroAuditoria {

    private final UUID id;
    private final Long usuarioResponsavelId;
    private final RecursoAuditoria recurso;
    private final String recursoId;
    private final AcaoAuditoria acao;
    private final Map<String, Object> dadosAnteriores;
    private final Map<String, Object> dadosNovos;
    private final String ipOrigem;
    private final Instant criadoEm;

    public RegistroAuditoria(UUID id, Long usuarioResponsavelId,
            RecursoAuditoria recurso, String recursoId, AcaoAuditoria acao,
            Map<String, Object> dadosAnteriores, Map<String, Object> dadosNovos,
            String ipOrigem, Instant criadoEm) {

        Objects.requireNonNull(id, "Id não pode ser nulo");
        Objects.requireNonNull(recurso, "Recurso não pode ser nulo");
        Objects.requireNonNull(recursoId, "RecursoId não pode ser nulo");
        Objects.requireNonNull(acao, "Ação não pode ser nula");
        Objects.requireNonNull(criadoEm, "Data de criação não pode ser nula");

        if (recursoId.isBlank()) {
            throw new RegistroAuditoriaInvalidoException(
                "Identificador do recurso não pode estar em branco");
        }

        if (recursoId.length() > 100) {
            throw new RegistroAuditoriaInvalidoException(
                "Identificador do recurso excede 100 caracteres");
        }

        if (ipOrigem != null && ipOrigem.length() > 45) {
            throw new RegistroAuditoriaInvalidoException(
                "IP de origem excede 45 caracteres");
        }

        this.id = id;
        this.usuarioResponsavelId = usuarioResponsavelId;
        this.recurso = recurso;
        this.recursoId = recursoId;
        this.acao = acao;

        this.dadosAnteriores = dadosAnteriores == null
                ? null
                : Collections.unmodifiableMap(new HashMap<>(dadosAnteriores));

        this.dadosNovos = dadosNovos == null
                ? null
                : Collections.unmodifiableMap(new HashMap<>(dadosNovos));

        this.ipOrigem = ipOrigem;
        this.criadoEm = criadoEm;
    }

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
}