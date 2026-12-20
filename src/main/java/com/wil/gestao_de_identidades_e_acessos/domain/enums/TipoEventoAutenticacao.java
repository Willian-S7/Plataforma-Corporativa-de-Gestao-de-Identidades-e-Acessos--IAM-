package com.wil.gestao_de_identidades_e_acessos.domain.enums;

public enum TipoEventoAutenticacao {
    LOGIN_SUCESSO,
    LOGIN_FALHA,
    USUARIO_BLOQUEADO,
    LOGOUT,

    TOKEN_RENOVADO,
    REFRESH_TOKEN_REUTILIZADO,

    SENHA_ALTERADA,
    RECUPERACAO_SENHA_SOLICITADA,
    SENHA_REDEFINIDA,
    
    SESSAO_REVOGADA,
    TODAS_SESSOES_REVOGADAS
}
