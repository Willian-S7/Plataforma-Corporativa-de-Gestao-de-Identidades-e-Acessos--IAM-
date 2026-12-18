package com.wil.gestao_de_identidades_e_acessos.infrastructure.security.jwt;

import java.nio.charset.Charset;
import java.time.Instant;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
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

    public JwtDecoderConfig(@Value("${iam.jwt.secret}") String jwtKey, @Value("${iam.jwt.issuer}") String issuer, @Value("${iam.jwt.audience}") String audience) {
        this.jwtKey = jwtKey;
        this.issuer = issuer;
        this.audience = audience;
    }

    

    @Bean
    public JwtDecoder jwtDecoder() {
        SecretKey key = new SecretKeySpec(jwtKey.getBytes(Charset.forName("UTF-32")), "HmacSHA256");

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
                                .macAlgorithm(MacAlgorithm.HS256).build();

        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(issuer);

        OAuth2TokenValidator<Jwt> audienceValidator = new JwtClaimValidator<List<String>>("aud", aud -> aud != null && aud.contains(audience));

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuerValidator, audienceValidator));

        OAuth2TokenValidator<Jwt> expirationValidator = new JwtClaimValidator<Instant>("exp", exp -> exp != null);



        return decoder;
 }
}
