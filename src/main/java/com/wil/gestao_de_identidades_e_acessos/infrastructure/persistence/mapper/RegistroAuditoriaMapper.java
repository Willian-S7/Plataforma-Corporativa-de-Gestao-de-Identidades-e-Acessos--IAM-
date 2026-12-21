package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.domain.model.RegistroAuditoria;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.RegistroAuditoriaEntity;

@Component
public class RegistroAuditoriaMapper {

    public RegistroAuditoriaEntity toEntity(RegistroAuditoria domain) {
        RegistroAuditoriaEntity entity = new RegistroAuditoriaEntity(domain.getId(), domain.getUsuarioResponsavelId(), domain.getRecurso(), domain.getRecursoId(), domain.getAcao(), domain.getDadosAnteriores(), domain.getDadosNovos(), domain.getIpOrigem(), domain.getCriadoEm());

        return entity;
    }

    public RegistroAuditoria toDomain(RegistroAuditoriaEntity entity) {
        RegistroAuditoria domain = new RegistroAuditoria(entity.getId(), entity.getUsuarioResponsavelId(), entity.getRecurso(), entity.getRecursoId(), entity.getAcao(), entity.getDadosAnteriores(), entity.getDadosNovos(), entity.getIpOrigem(), entity.getCriadoEm());

        return domain;
    }
}
