package com.wil.gestao_de_identidades_e_acessos.application.dto.output;

import java.time.Instant;

public record TokenOutput(
    String acessToken,
    Instant expiresAt
) {

}
