package com.wil.gestao_de_identidades_e_acessos.infrastructure.crypto;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.CriarUsuarioInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.RequestFingerprintGenerator;

@Component
public class HmacRequestFingerprintGenerator implements RequestFingerprintGenerator {

    private final String secret;
    private final RequestFingerprintDataSerializer requestFingerprintDataSerializer;

    public HmacRequestFingerprintGenerator(@Value("${iam.idempotency.hmac-secret}") String secret, RequestFingerprintDataSerializer requestFingerprintDataSerializer) {
        this.secret = secret;
        this.requestFingerprintDataSerializer = requestFingerprintDataSerializer;
    }

    @Override
    public String gerar(CriarUsuarioInput input) {

        try {
            byte[] chaveBYTES = secret.getBytes(StandardCharsets.UTF_8);

            SecretKeySpec secretKeySpec = new SecretKeySpec(chaveBYTES, "HmacSHA256");

            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(secretKeySpec);

            byte[] hmacBYTES = mac.doFinal(requestFingerprintDataSerializer.serialize(input)
            .getBytes(Charset.forName("UTF-32")));

            HexFormat hexFormat = HexFormat.of();

            String fingerprint = hexFormat.formatHex(hmacBYTES);

            return fingerprint;

        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Não foi possível gerar a fingerprint da requisição", e);
        }
    }
}
