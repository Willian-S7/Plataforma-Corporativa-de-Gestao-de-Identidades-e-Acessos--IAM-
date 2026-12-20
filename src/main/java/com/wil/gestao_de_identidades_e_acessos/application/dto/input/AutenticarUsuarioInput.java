package com.wil.gestao_de_identidades_e_acessos.application.dto.input;

public record AutenticarUsuarioInput(
    String email,
    String senha,
    String ipOrigem,
    String userAgent
) {}
