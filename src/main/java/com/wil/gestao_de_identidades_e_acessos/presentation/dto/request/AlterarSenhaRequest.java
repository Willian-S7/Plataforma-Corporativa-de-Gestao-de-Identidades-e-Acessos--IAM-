package com.wil.gestao_de_identidades_e_acessos.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AlterarSenhaRequest(
    @NotBlank
    String senhaAtual,
    @NotBlank
    String novaSenha
) {

}
