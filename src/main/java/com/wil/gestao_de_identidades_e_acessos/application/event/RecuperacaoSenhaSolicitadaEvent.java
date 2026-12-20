package com.wil.gestao_de_identidades_e_acessos.application.event;

import java.time.Instant;

public record RecuperacaoSenhaSolicitadaEvent(
    String email,
    String tokenOriginal,
    Instant expiraEm
) {
}
