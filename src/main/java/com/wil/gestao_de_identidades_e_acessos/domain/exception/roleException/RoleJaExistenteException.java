package com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException;

public class RoleJaExistenteException extends RuntimeException{

    public RoleJaExistenteException (String message) {
        super(message);
    }

}
