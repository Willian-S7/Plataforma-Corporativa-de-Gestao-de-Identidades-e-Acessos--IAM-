package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.domain.model.TokenRecuperacaoSenha;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.TokenRecuperacaoSenhaEntity;

@Component
public class TokenRecuperacaoSenhaMapper {

    public TokenRecuperacaoSenhaEntity toEntity(TokenRecuperacaoSenha domain) {
        TokenRecuperacaoSenhaEntity entity = new TokenRecuperacaoSenhaEntity(domain.getId(), domain.getUsuarioId(), domain.getTokenHash(), domain.getCriadoEm(), domain.getExpiraEm(), domain.getUtilizadoEm(), domain.getRevogadoEm());

        return entity;
    }

    public TokenRecuperacaoSenha toDomain(TokenRecuperacaoSenhaEntity entity) {
        TokenRecuperacaoSenha domain = new TokenRecuperacaoSenha(entity.getId(), entity.getUsuarioId(), entity.getTokenHash(), entity.getCriadoEm(), entity.getExpiraEm(), entity.getUtilizadoEm(), entity.getRevogadoEm());

        return domain;
    }
}
