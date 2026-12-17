package com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException;

public class PermissaoNaoAtribuidaException extends RuntimeException{
    public PermissaoNaoAtribuidaException(String message) {
        super(message);
    }
}
