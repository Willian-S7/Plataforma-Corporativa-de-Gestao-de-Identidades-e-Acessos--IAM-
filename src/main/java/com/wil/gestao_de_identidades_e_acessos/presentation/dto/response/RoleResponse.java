package com.wil.gestao_de_identidades_e_acessos.presentation.dto.response;

import java.time.Instant;
import java.util.Set;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.Permissao;

public record RoleResponse(
    Long id,
    String codigo,
    String nome,
    String descricao,
    boolean ativo,
    Instant dataCriacao,
    Set<Permissao> permissoes
) {

}
