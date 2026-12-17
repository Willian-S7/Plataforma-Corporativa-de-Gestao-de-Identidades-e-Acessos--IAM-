package com.wil.gestao_de_identidades_e_acessos.application.dto.input;

public record AtualizarGrupoInput(
    Long id,
    String nome,
    String descricao
) {
}
