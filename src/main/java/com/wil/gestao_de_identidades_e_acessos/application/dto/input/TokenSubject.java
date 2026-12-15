package com.wil.gestao_de_identidades_e_acessos.application.dto.input;

import java.util.Set;

public record TokenSubject(
    Long usuarioId,
    Set<String> roles,
    Set<String> permissions
) {

}
