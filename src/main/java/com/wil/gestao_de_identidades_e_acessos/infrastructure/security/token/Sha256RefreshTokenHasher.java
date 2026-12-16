package com.wil.gestao_de_identidades_e_acessos.infrastructure.security.token;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.application.port.RefreshTokenHasher;

@Component
public class Sha256RefreshTokenHasher implements RefreshTokenHasher{

    @Override
    public String gerarHash(String token) {
        
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException erro) {
            throw new IllegalStateException("SHA-256 não disponivel", erro);
        }

        byte[] bytes = token.getBytes(StandardCharsets.UTF_32);
        
        byte[] hash = digest.digest(bytes);

        String hashGerado = HexFormat.of().formatHex(hash);
        
        return hashGerado;
    }

}
