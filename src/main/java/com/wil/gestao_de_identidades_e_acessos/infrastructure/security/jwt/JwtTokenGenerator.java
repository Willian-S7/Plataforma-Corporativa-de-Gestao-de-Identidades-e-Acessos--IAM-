package com.wil.gestao_de_identidades_e_acessos.infrastructure.security.jwt;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.TokenSubject;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.TokenOutput;
import com.wil.gestao_de_identidades_e_acessos.application.port.TokenGenerator;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.SessaoInvalidaException;

@Component
public class JwtTokenGenerator implements TokenGenerator {

    private final Duration timeToLive;
    private final String audience;
    private final String issuer;
    private final String jwtKey;

    public JwtTokenGenerator(
        @Value("${iam.jwt.ttl}") Duration timeToLive, @Value("${iam.jwt.audience}") String audience,
        @Value("${iam.jwt.issuer}") String issuer, @Value("${iam.jwt.secret}") String jwtKey
    ) {
        this.timeToLive = timeToLive;
        this.audience = audience;
        this.issuer = issuer;
        this.jwtKey = jwtKey;
    }

    @Override
    public TokenOutput gerar(TokenSubject subject) {
        Instant agora = Instant.now();
        Instant expiracao = agora.plus(timeToLive);

        if (!agora.isBefore(subject.sessaoExpiraEm())) {
            throw new SessaoInvalidaException("Sessão expirada");
        }

        if (expiracao.isAfter(subject.sessaoExpiraEm())) {
            expiracao = subject.sessaoExpiraEm();
        }

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
            .subject(subject.usuarioId().toString())
            .issuer(issuer)
            .audience(audience)
            .issueTime(Date.from(agora))
            .expirationTime(Date.from(expiracao))
            .jwtID(UUID.randomUUID().toString())
            .claim("sid", subject.sessaoId().toString())
            .claim("token_use", "access")
            .claim("roles", List.copyOf(subject.roles()))
            .claim("permissions", List.copyOf(subject.permissions()))
            .build();

        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.HS256)
                .type(JOSEObjectType.JWT).build();

        try{
            SignedJWT jwt = new SignedJWT(header, claims);
            jwt.sign(new MACSigner(jwtKey.getBytes(StandardCharsets.UTF_32)));
            return new TokenOutput(jwt.serialize(), expiracao);

        } catch (JOSEException erro) {
            throw new IllegalStateException("Erro ao emitir token", erro);
        }
    }

}
