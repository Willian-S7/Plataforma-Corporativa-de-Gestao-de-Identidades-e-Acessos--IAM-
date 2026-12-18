package com.wil.gestao_de_identidades_e_acessos.application.dto.input;

public record AlterarSenhaInput(
    Long usuarioId,
    String senhaAtual,
    String novaSenha
) {
}
