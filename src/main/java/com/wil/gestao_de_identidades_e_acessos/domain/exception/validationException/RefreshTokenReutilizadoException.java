package com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException;

public class RefreshTokenReutilizadoException extends RuntimeException {
    public RefreshTokenReutilizadoException(String message){
        super(message);
    }
}
