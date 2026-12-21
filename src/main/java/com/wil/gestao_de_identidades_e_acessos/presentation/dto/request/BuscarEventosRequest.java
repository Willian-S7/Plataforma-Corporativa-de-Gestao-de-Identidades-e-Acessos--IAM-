package com.wil.gestao_de_identidades_e_acessos.presentation.dto.request;

import java.time.Instant;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

public record BuscarEventosRequest(
    @Positive
    Long usuarioId,
    TipoEventoAutenticacao tipo,
    Instant dataInicio,
    Instant dataFim,
    @Min(0)
    Integer page,
    @Min(1) @Max(100)
    Integer size
) {

}
