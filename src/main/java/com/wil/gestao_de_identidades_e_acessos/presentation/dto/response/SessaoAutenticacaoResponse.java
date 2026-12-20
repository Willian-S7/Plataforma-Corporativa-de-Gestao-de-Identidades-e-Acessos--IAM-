package com.wil.gestao_de_identidades_e_acessos.presentation.dto.response;

import java.time.Instant;
import java.util.UUID;

public record SessaoAutenticacaoResponse(
    UUID id,
    Instant criadoEm,
    Instant ultimoUsoEm,
    Instant expiraEm,
    boolean sessaoAtual
) {

}
