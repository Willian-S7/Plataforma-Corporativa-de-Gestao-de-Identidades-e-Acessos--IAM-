package com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException;

public class GrupoNaoAtribuidoUsuarioException extends RuntimeException{
    public GrupoNaoAtribuidoUsuarioException(String message){
        super(message);
    }
}
