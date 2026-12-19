package com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException;

public class NovaSenhaIgualAnteriorException extends RuntimeException{
    public NovaSenhaIgualAnteriorException(String message) {
        super(message);
    }
}
