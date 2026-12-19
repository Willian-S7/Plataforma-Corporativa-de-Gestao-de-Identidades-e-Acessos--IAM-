package com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException;

public class SenhaInvalidaException extends RuntimeException{
    public SenhaInvalidaException(String message) {
        super(message);
    }
}
