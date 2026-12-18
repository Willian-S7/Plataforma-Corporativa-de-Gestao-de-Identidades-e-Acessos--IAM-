package com.wil.gestao_de_identidades_e_acessos.infrastructure.security.jwt;

import java.nio.charset.Charset;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@Configuration
public class JwtDecoderConfig {

    private final String jwtKey;
    private final String issuer;
    private final String audience;
    private final SessaoJwtValidator sessaoJwtValidator;

    public JwtDecoderConfig(@Value("${iam.jwt.secret}") String jwtKey, @Value("${iam.jwt.issuer}") String issuer, @Value("${iam.jwt.audience}") String audience, SessaoJwtValidator sessaoJwtValidator) {
        this.jwtKey = jwtKey;
        this.issuer = issuer;
        this.audience = audience;
        this.sessaoJwtValidator = sessaoJwtValidator;
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        SecretKey key = new SecretKeySpec(jwtKey.getBytes(Charset.forName("UTF-32")), "HmacSHA256");

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
                                .macAlgorithm(MacAlgorithm.HS256).build();

        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(issuer);

        OAuth2TokenValidator<Jwt> audienceValidator = new JwtClaimValidator<List<String>>("aud", aud -> aud != null && aud.contains(audience));

        OAuth2TokenValidator<Jwt> expirationValidator = new JwtClaimValidator<Instant>("exp", exp -> exp != null);

        OAuth2TokenValidator<Jwt> tokenUseValidator = new JwtClaimValidator<String>("token_use", tokenUse -> "access".equals(tokenUse));

        OAuth2TokenValidator<Jwt> subjectValidator = new JwtClaimValidator<String>("sub", this::validarUsuarioId);

        OAuth2TokenValidator<Jwt> sessionValidator = new JwtClaimValidator<String>(
            "sid", this::validarSessaoId);

        OAuth2TokenValidator<Jwt> claimsValidator = new DelegatingOAuth2TokenValidator<>(
                issuerValidator, audienceValidator, expirationValidator,
                tokenUseValidator, subjectValidator, sessionValidator);

        decoder.setJwtValidator(token -> {
            OAuth2TokenValidatorResult result = claimsValidator.validate(token);

            if (result.hasErrors()) {
                return result;
            }
            return sessaoJwtValidator.validate(token);
        });

        return decoder;
    }

    private boolean validarUsuarioId(String sub) {
    if (sub == null || sub.isBlank()) {
        return false;
    }

    try {
        return Long.parseLong(sub) > 0;
    } catch (NumberFormatException erro) {
        return false;
    }
}

    private boolean validarSessaoId(String sid) {
        if (sid == null || sid.isBlank()) {
            return false;
        }

        try {
            UUID uuid = UUID.fromString(sid);
            return uuid.toString().equalsIgnoreCase(sid);
        } catch (IllegalArgumentException erro) {
            return false;
        }
    }
}
