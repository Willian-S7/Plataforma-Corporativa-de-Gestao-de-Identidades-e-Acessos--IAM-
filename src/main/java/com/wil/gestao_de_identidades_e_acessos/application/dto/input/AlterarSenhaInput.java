package com.wil.gestao_de_identidades_e_acessos.application.dto.input;

import java.util.UUID;

public record AlterarSenhaInput(
    Long usuarioId,
    String senhaAtual,
    String novaSenha,
    UUID sessaoId,
    String ipOrigem,
    String userAgent
) {
}
