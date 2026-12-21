package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.adapter;

import org.springframework.stereotype.Repository;

import com.wil.gestao_de_identidades_e_acessos.application.port.RegistroAuditoriaRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.RegistroAuditoria;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.RegistroAuditoriaEntity;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper.RegistroAuditoriaMapper;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository.RegistroAuditoriaJpaRepository;

@Repository
public class RegistroAuditoriaAdapter implements RegistroAuditoriaRepository{

    private final RegistroAuditoriaJpaRepository registroAuditoriaJpaRepository;
    private final RegistroAuditoriaMapper registroAuditoriaMapper;

    public RegistroAuditoriaAdapter(RegistroAuditoriaJpaRepository registroAuditoriaJpaRepository,
            RegistroAuditoriaMapper registroAuditoriaMapper) {
        this.registroAuditoriaJpaRepository = registroAuditoriaJpaRepository;
        this.registroAuditoriaMapper = registroAuditoriaMapper;
    }

    @Override
    public RegistroAuditoria save(RegistroAuditoria registroAuditoria) {
        
        RegistroAuditoriaEntity entity = registroAuditoriaMapper.toEntity(registroAuditoria);
        RegistroAuditoriaEntity salvo = registroAuditoriaJpaRepository.save(entity);
        return registroAuditoriaMapper.toDomain(salvo);
    }

}
