package com.wil.gestao_de_identidades_e_acessos.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.RefreshTokenInvalidoException;
public class RefreshToken {

    private UUID id;
    private UUID sessaoId;
    private String tokenHash;
    private Instant emitidoEm;
    private Instant expiraEm;
    private Instant utilizadoEm;
    private UUID substituidoPor;
    public UUID getId() {
        return id;
    }
    public UUID getSessaoId() {
        return sessaoId;
    }
    public String getTokenHash() {
        return tokenHash;
    }
    public Instant getEmitidoEm() {
        return emitidoEm;
    }
    public Instant getExpiraEm() {
        return expiraEm;
    }
    public Instant getUtilizadoEm() {
        return utilizadoEm;
    }
    public UUID getSubstituidoPor() {
        return substituidoPor;
    }

    public RefreshToken(UUID id, UUID sessaoId, String tokenHash, Instant emitidoEm, Instant expiraEm) {

        Objects.requireNonNull(id, "id não pode ser nulo");
        Objects.requireNonNull(sessaoId, "sessaoId não pode ser nulo");
        Objects.requireNonNull(tokenHash, "tokenHash não pode ser nulo");
        Objects.requireNonNull(emitidoEm, "emitidoEm não pode ser nulo");
        Objects.requireNonNull(expiraEm, "expiraEm não pode ser nulo");

        if(tokenHash.isBlank()){
            throw new RefreshTokenInvalidoException("tokenHash vazio");
        }

        garantirExpiracaoPosEmitido(emitidoEm, expiraEm);
        this.id = id;
        this.sessaoId = sessaoId;
        this.tokenHash = tokenHash;
        this.emitidoEm = emitidoEm;
        this.expiraEm = expiraEm;

    }

    public RefreshToken(UUID id, UUID sessaoId, String tokenHash, Instant emitidoEm, Instant expiraEm, Instant utilizadoEm, UUID substituidoPor) {

        Objects.requireNonNull(id, "id não pode ser nulo");
        Objects.requireNonNull(sessaoId, "sessaoId não pode ser nulo");
        Objects.requireNonNull(tokenHash, "tokenHash não pode ser nulo");
        Objects.requireNonNull(emitidoEm, "emitidoEm não pode ser nulo");
        Objects.requireNonNull(expiraEm, "expiraEm não pode ser nulo");

        if(tokenHash.isBlank()){
            throw new RefreshTokenInvalidoException("tokenHash vazio");
        }

        garantirExpiracaoPosEmitido(emitidoEm, expiraEm);
        this.id = id;
        this.sessaoId = sessaoId;
        this.tokenHash = tokenHash;
        this.emitidoEm = emitidoEm;
        this.expiraEm = expiraEm;
        this.utilizadoEm = utilizadoEm;
        this.substituidoPor = substituidoPor;
    }

    protected RefreshToken() {
    }

    private void garantirExpiracaoPosEmitido(Instant emitidoEm, Instant expiraEm) {
        if (!emitidoEm.isBefore(expiraEm)) {
            throw new RefreshTokenInvalidoException("Sessão invalidada");
        }
    }

    public boolean estaExpirada(Instant atual) {
        Objects.requireNonNull(atual, "Instant atual não pode ser nulo");
        return !atual.isBefore(expiraEm);
    }

    public boolean jaUtilizado() {
        return utilizadoEm != null;
    }

    public boolean foiSubstituido() {
        return substituidoPor != null;
    }

    public void registrarSubstituicao(UUID tokenNovo) {
        Objects.requireNonNull(tokenNovo, "tokenNovo atual não pode ser nulo");

        if (tokenNovo.equals(id)) {
            throw new RefreshTokenInvalidoException("O próprio token não pode substiui-lo");
        }

        if (!jaUtilizado()) {
            throw new  RefreshTokenInvalidoException("Não é possível substituir um token não utilizado");
        }

        if (foiSubstituido()) {
            throw new RefreshTokenInvalidoException("Token já foi substituído");
        }

        substituidoPor = tokenNovo;
    }

    public void registrarUtilizacao(Instant atual) {
        Objects.requireNonNull(atual, "tokenNovo atual não pode ser nulo");

        if (estaExpirada(atual)) {
            throw new  RefreshTokenInvalidoException("Token expirado");
        }

        if (jaUtilizado()){
            throw new RefreshTokenInvalidoException("Token já foi utilizado");
        }

        if (foiSubstituido()) {
            throw new RefreshTokenInvalidoException("Token já foi substituído");
        }

        if (atual.isBefore(emitidoEm)) {
            throw new RefreshTokenInvalidoException("Utilização anterior à emissão");
        }

        utilizadoEm = atual;
    }
}
