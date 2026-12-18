package com.wil.gestao_de_identidades_e_acessos.infrastructure.security.jwt;

import java.util.UUID;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.ValidarSessaoAutenticacaoUseCase;

@Component
public class SessaoJwtValidator implements OAuth2TokenValidator<Jwt>{

    private final ValidarSessaoAutenticacaoUseCase validarSessaoAutenticacaoUseCase;

    public SessaoJwtValidator(ValidarSessaoAutenticacaoUseCase validarSessaoAutenticacaoUseCase) {
        this.validarSessaoAutenticacaoUseCase = validarSessaoAutenticacaoUseCase;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {

        Long sub;
        UUID sid;
 
        try {
           String subject = token.getSubject();
           String sidClaim = token.getClaimAsString("sid");

           if (subject == null || subject.isBlank() || sidClaim == null || sidClaim.isBlank()) {
                return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Token inválido", null));
            }

           sub = Long.parseLong(subject);
           sid = UUID.fromString(sidClaim);
           
           boolean sessaoValida = validarSessaoAutenticacaoUseCase.validarSessao(sub, sid);

           if (sessaoValida) {
               return OAuth2TokenValidatorResult.success();
           }

        } catch (IllegalArgumentException erro) {
            return OAuth2TokenValidatorResult.failure( new OAuth2Error("invalid_token", "Token inválido", null));
        }

        return OAuth2TokenValidatorResult.failure(
                new OAuth2Error("invalid_token", "Sessão inválida ou expirada", null));
    }

}
