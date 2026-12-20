package com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException;

public class TokenRecuperacaoSenhaInvalidoException extends RuntimeException{
    public TokenRecuperacaoSenhaInvalidoException(String message) {
        super(message);
    }
}
