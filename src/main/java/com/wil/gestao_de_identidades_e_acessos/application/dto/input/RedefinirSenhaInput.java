package com.wil.gestao_de_identidades_e_acessos.application.dto.input;

public record RedefinirSenhaInput(
    String token,
    String novaSenha
) {

}
