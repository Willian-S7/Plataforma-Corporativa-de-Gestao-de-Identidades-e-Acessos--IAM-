package com.wil.gestao_de_identidades_e_acessos.presentation.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;

public record EventoAutenticacaoResponse(
    UUID id,
    Long usuarioId,
    UUID sessaoId,
    TipoEventoAutenticacao tipo,
    String ipOrigem,
    String userAgent,
    Instant criadoEm
) {

}
