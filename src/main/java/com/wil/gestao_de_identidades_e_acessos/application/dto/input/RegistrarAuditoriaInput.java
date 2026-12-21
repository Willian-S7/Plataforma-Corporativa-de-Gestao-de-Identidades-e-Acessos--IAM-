package com.wil.gestao_de_identidades_e_acessos.application.dto.input;

import java.util.Map;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.AcaoAuditoria;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.RecursoAuditoria;

public record RegistrarAuditoriaInput(
    RecursoAuditoria recurso,
    String recursoId,
    AcaoAuditoria acao,
    Map<String, Object> dadosAnteriores,
    Map<String, Object> dadosNovos
) {
}
