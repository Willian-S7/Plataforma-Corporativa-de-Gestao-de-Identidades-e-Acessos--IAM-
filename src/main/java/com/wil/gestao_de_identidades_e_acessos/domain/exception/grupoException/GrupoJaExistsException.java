package com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException;

public class GrupoJaExistsException extends RuntimeException{


    public GrupoJaExistsException(String message){
        super(message);
    }

}
