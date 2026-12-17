package com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException;

public class RoleNaoEncontradaException extends RuntimeException{

    public RoleNaoEncontradaException (String message) {
        super(message);
    }

}
