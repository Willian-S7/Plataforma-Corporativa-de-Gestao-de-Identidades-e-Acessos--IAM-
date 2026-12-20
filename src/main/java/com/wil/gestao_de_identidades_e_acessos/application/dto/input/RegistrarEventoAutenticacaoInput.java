package com.wil.gestao_de_identidades_e_acessos.application.dto.input;

import java.util.UUID;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;

public record RegistrarEventoAutenticacaoInput(
    Long usuarioId,
    UUID sessaoId,
    TipoEventoAutenticacao tipo,
    String ipOrigem,
    String userAgent
) {

}
