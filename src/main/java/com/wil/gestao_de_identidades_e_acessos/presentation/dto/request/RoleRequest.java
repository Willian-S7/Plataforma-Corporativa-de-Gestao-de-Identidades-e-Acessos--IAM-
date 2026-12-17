package com.wil.gestao_de_identidades_e_acessos.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RoleRequest(
    @NotBlank
    String codigo,
    @NotBlank
    String nome,
    @NotBlank
    String descricao
) {

}
