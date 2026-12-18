package com.wil.gestao_de_identidades_e_acessos.presentation.dto.response;

import java.time.Instant;

public record TokenResponse(
    String accessToken,
    String refreshToken,
    Instant expiresAt
) {
}
