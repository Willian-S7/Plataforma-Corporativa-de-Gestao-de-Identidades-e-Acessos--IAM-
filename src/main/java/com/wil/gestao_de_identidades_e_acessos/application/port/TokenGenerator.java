package com.wil.gestao_de_identidades_e_acessos.application.port;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.TokenSubject;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.TokenOutput;

public interface TokenGenerator {

    TokenOutput gerar(TokenSubject subject);

}
