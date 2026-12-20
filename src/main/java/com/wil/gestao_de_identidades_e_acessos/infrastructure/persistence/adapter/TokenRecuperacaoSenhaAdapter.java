package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.adapter;

import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.wil.gestao_de_identidades_e_acessos.application.port.TokenRecuperacaoSenhaRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.TokenRecuperacaoSenha;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.TokenRecuperacaoSenhaEntity;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper.TokenRecuperacaoSenhaMapper;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository.TokenRecuperacaoSenhaJpaRepository;

@Repository
public class TokenRecuperacaoSenhaAdapter implements TokenRecuperacaoSenhaRepository{

    private final TokenRecuperacaoSenhaMapper tokenRecuperacaoSenhaMapper;
    private final TokenRecuperacaoSenhaJpaRepository tokenRecuperacaoSenhaJpaRepository;

    public TokenRecuperacaoSenhaAdapter(TokenRecuperacaoSenhaMapper tokenRecuperacaoSenhaMapper,
            TokenRecuperacaoSenhaJpaRepository tokenRecuperacaoSenhaJpaRepository) {
        this.tokenRecuperacaoSenhaMapper = tokenRecuperacaoSenhaMapper;
        this.tokenRecuperacaoSenhaJpaRepository = tokenRecuperacaoSenhaJpaRepository;
    }

    @Override
    public TokenRecuperacaoSenha save(TokenRecuperacaoSenha token) {

        TokenRecuperacaoSenhaEntity entity = tokenRecuperacaoSenhaMapper.toEntity(token);
        TokenRecuperacaoSenhaEntity salvo = tokenRecuperacaoSenhaJpaRepository.save(entity);
        return tokenRecuperacaoSenhaMapper.toDomain(salvo);
    }

    @Override
    public Optional<Long> buscarUsuarioIdPorTokenHash(String tokenHash) {
        return tokenRecuperacaoSenhaJpaRepository.buscarUsuarioIdPorTokenHash(tokenHash);
    }

    @Override
    public Optional<TokenRecuperacaoSenha> findByTokenHashForUpdate(String tokenHash) {
        return tokenRecuperacaoSenhaJpaRepository.findByTokenHashForUpdate(tokenHash).map(token -> tokenRecuperacaoSenhaMapper.toDomain(token));
    }

    @Override
    public int revogarTokensAtivosPorUsuario(Long usuarioId, Instant agora) {
        return tokenRecuperacaoSenhaJpaRepository.revogarTokensAtivosPorUsuario(usuarioId, agora);
    }

}
