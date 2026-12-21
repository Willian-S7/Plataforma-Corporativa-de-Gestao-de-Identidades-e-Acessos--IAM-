package com.wil.gestao_de_identidades_e_acessos.infrastructure.crypto;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.CriarUsuarioInput;

@Component
public class RequestFingerprintDataSerializer {

    public String serialize(CriarUsuarioInput input) {

        String dados = input.email() + "/" + input.nome() + "/" + input.departamentoId() + "/" + input.senha();

        return dados;
    }
}
