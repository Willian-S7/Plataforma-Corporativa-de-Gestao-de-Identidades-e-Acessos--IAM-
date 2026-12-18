package com.wil.gestao_de_identidades_e_acessos.application.dto.output;

import java.util.UUID;

public record CriarRefreshTokenOutput(
    UUID id,
    String refreshToken
) {
}
