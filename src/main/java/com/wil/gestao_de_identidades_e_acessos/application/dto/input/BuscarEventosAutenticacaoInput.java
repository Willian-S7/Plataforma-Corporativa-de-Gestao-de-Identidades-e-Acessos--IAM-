package com.wil.gestao_de_identidades_e_acessos.application.dto.input;

import java.time.Instant;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;

public record BuscarEventosAutenticacaoInput(
    Long usuarioId,
    TipoEventoAutenticacao tipo,
    Instant dataInicio,
    Instant dataFim,
    int page,
    int size
) {}
