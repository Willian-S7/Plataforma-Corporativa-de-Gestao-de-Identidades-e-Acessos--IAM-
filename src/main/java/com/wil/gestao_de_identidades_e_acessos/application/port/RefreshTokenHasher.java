package com.wil.gestao_de_identidades_e_acessos.application.port;

public interface RefreshTokenHasher {
    
    String gerarHash(String token);
}
