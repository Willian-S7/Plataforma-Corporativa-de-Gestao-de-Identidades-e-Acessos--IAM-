package com.wil.gestao_de_identidades_e_acessos.application.port;

import java.time.Instant;

public interface EmailRecuperacaoSenhaSender {

     void enviar(String email, String tokenOriginal, Instant expiraEm);

}
