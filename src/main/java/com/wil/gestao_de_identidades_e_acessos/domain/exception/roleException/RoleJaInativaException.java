package com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException;

public class RoleJaInativaException extends RuntimeException{

    public RoleJaInativaException (String message) {
        super(message);
    }

}
