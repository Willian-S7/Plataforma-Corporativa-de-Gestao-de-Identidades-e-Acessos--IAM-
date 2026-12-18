package com.wil.gestao_de_identidades_e_acessos.application.port;

import java.util.Optional;
import java.util.UUID;

import com.wil.gestao_de_identidades_e_acessos.domain.model.RefreshToken;

public interface RefreshTokenRepository {

    RefreshToken save(RefreshToken refreshToken);

    Optional<RefreshToken> findById(UUID id);

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    Optional<RefreshToken> findByTokenHashForUpdate(String tokenHash);
}
