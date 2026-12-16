package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.domain.model.RefreshToken;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.RefreshTokenEntity;

@Component
public class RefreshTokenMapper {

    public RefreshTokenEntity toEntity(RefreshToken refresh) {
        RefreshTokenEntity entity = new RefreshTokenEntity(refresh.getId(), refresh.getSessaoId(), refresh.getTokenHash(), refresh.getEmitidoEm(), refresh.getExpiraEm(), refresh.getUtilizadoEm(), refresh.getSubstituidoPor());

        return entity;
    }

    public RefreshToken toDomain(RefreshTokenEntity entity) {
        RefreshToken domain = new RefreshToken(entity.getId(), entity.getSessaoId(), entity.getTokenHash(), entity.getEmitidoEm(), entity.getExpiraEm(), entity.getUtilizadoEm(), entity.getSubstituidoPor());

        return domain;
    }

}
