package com.wil.gestao_de_identidades_e_acessos.application.port;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.CriarUsuarioInput;
@Component
public interface RequestFingerprintGenerator {

    String gerar(CriarUsuarioInput input);
}
