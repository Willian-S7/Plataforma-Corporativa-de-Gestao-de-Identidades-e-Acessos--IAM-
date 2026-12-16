package com.wil.gestao_de_identidades_e_acessos.infrastructure.security.token;

import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.application.port.RefreshTokenGenerator;

@Component
public class SecureRefreshTokenGenerator implements RefreshTokenGenerator{

    private final SecureRandom random =  new SecureRandom();

    @Override
    public String gerar() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
