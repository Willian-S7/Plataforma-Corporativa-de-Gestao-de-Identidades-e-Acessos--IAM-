package com.wil.gestao_de_identidades_e_acessos.application.dto.input;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record TokenSubject(
    Long usuarioId,
    UUID sessaoId,
    Instant sessaoExpiraEm,
    Set<String> roles,
    Set<String> permissions
) {

}
