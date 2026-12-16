
package com.wil.gestao_de_identidades_e_acessos.application.dto.output;

import java.time.Instant;

public record AutenticarUsuarioOutput(
    String accessToken,
    String refreshToken,
    Instant expiresAt
) {

}
