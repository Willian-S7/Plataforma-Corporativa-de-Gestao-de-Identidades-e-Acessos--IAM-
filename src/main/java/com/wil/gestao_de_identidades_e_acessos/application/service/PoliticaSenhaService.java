package com.wil.gestao_de_identidades_e_acessos.application.service;


import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.SenhaInvalidaException;

@Service
public class PoliticaSenhaService {

    public void validarSenha(String senha) {

        if (senha == null || senha.isBlank()) {
            throw new SenhaInvalidaException("Senha não pode estar em branco");
        }

        if(senha.codePointCount(0, senha.length()) < 8) {
            throw new SenhaInvalidaException("Senha deve ter pelo menos 8 caracteres");
        }

        if(senha.codePointCount(0, senha.length()) > 24) {
            throw new SenhaInvalidaException("Senha pode ter no máximo 24 caracteres");
        }

        if (senha.codePoints().anyMatch(emoji ->
        (Character.isEmoji(emoji) && !Character.isDigit(emoji) && emoji != '#' && emoji != '*') || emoji == 0x20E3)) {
            throw new SenhaInvalidaException("A senha não pode conter emojis");
        }

        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new SenhaInvalidaException("Senha excede o limite de 72 bytes");
        }

    }

}
