package com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException;

public class SenhaAtualIncorretaException extends RuntimeException{
    public SenhaAtualIncorretaException(String message){
        super(message);
    }

}
