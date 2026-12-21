package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.adapter;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.wil.gestao_de_identidades_e_acessos.application.port.RefreshTokenRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.RefreshToken;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.RefreshTokenEntity;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper.RefreshTokenMapper;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository.RefreshTokenJpaRepository;

@Repository
public class RefreshTokenAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository refreshTokenJpaRepository;
    private final RefreshTokenMapper refreshTokenMapper;

    public RefreshTokenAdapter(RefreshTokenJpaRepository refreshTokenJpaRepository, RefreshTokenMapper refreshTokenMapper) {
        this.refreshTokenJpaRepository = refreshTokenJpaRepository;
        this.refreshTokenMapper = refreshTokenMapper;
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {

        RefreshTokenEntity entity = refreshTokenMapper.toEntity(refreshToken);
        RefreshTokenEntity salvo = refreshTokenJpaRepository.save(entity);

        return refreshTokenMapper.toDomain(salvo);
    }

    @Override
    public Optional<RefreshToken> findById(UUID id) {
        return refreshTokenJpaRepository.findById(id).map(token -> refreshTokenMapper.toDomain(token));
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return refreshTokenJpaRepository.findByTokenHash(tokenHash).map(token -> refreshTokenMapper.toDomain(token));
    }

    @Override
    public Optional<RefreshToken> findByTokenHashForUpdate(String tokenHash) {
        return refreshTokenJpaRepository.findByTokenHashForUpdate(tokenHash).map(refreshTokenMapper::toDomain);
    }
}
