package com.wil.gestao_de_identidades_e_acessos.presentation.dto.response;

import java.time.Instant;

public record GrupoResponse(
    Long id,
    String nome,
    String descricao,
    boolean ativo,
    Instant dataCriacao
) {

}
