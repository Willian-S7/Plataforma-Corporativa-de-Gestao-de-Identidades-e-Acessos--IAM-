package com.wil.gestao_de_identidades_e_acessos.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.TokenRecuperacaoSenhaInvalidoException;

public class TokenRecuperacaoSenha {

private final UUID id;
private final Long usuarioId;
private final String tokenHash;
private final Instant criadoEm;
private final Instant expiraEm;
private Instant utilizadoEm;
private Instant revogadoEm;

public UUID getId() {
    return id;
}

public Long getUsuarioId() {
    return usuarioId;
}

public String getTokenHash() {
    return tokenHash;
}

public Instant getCriadoEm() {
    return criadoEm;
}

public Instant getExpiraEm() {
    return expiraEm;
}

public Instant getUtilizadoEm() {
    return utilizadoEm;
}

public Instant getRevogadoEm() {
    return revogadoEm;
}

public TokenRecuperacaoSenha(UUID id, Long usuarioId, String tokenHash, Instant criadoEm, Instant expiraEm, Instant utilizadoEm, Instant revogadoEm) {

    Objects.requireNonNull(id, "id não pode ser nulo");
    Objects.requireNonNull(usuarioId, "usuarioId não pode ser nulo");
    Objects.requireNonNull(tokenHash, "tokenHash não pode ser nulo");
    Objects.requireNonNull(criadoEm, "criadoEm não pode ser nulo");
    Objects.requireNonNull(expiraEm, "expiraEm não pode ser nulo");

    if (tokenHash.isBlank()) {
    throw new TokenRecuperacaoSenhaInvalidoException("Hash inválido");
    }

    if (!expiraEm.isAfter(criadoEm)) {
        throw new TokenRecuperacaoSenhaInvalidoException("Expiração inválida");
    }

    if (utilizadoEm != null && (utilizadoEm.isBefore(criadoEm) || !utilizadoEm.isBefore(expiraEm))) {
        throw new TokenRecuperacaoSenhaInvalidoException("Data de utilização inválida");
    }

    if (revogadoEm != null && revogadoEm.isBefore(criadoEm)) {
        throw new TokenRecuperacaoSenhaInvalidoException("Data de revogação inválida");
    }

    if (utilizadoEm != null && revogadoEm != null) {
        throw new TokenRecuperacaoSenhaInvalidoException("Token utilizado e revogado");
    }

    this.id = id;
    this.usuarioId = usuarioId;
    this.tokenHash = tokenHash;
    this.criadoEm = criadoEm;
    this.expiraEm = expiraEm;
    this.utilizadoEm = utilizadoEm;
    this.revogadoEm = revogadoEm;
}

public boolean estaValido(Instant atual) {
    return !atual.isBefore(criadoEm) && !estaExpirado(atual) && !estaRevogado() && !jaUtilizado();
}

public boolean jaUtilizado() {
    return utilizadoEm != null;
}

public boolean estaExpirado(Instant atual) {
    Objects.requireNonNull(atual, "Instant atual não pode ser nulo");

    return !atual.isBefore(expiraEm);
}

public boolean estaRevogado() {
    return revogadoEm != null;
}

public void revogar(Instant atual) {
    Objects.requireNonNull(atual, "Instant atual não pode ser nulo");

    if (estaRevogado() || jaUtilizado()) {
        throw new TokenRecuperacaoSenhaInvalidoException("Token inválido");
    }

    if (atual.isBefore(criadoEm)) {
        throw new TokenRecuperacaoSenhaInvalidoException("Data de revogação inválida");
    }

    this.revogadoEm = atual;
}

public void registrarUso(Instant atual) {
    Objects.requireNonNull(atual, "Instant atual não pode ser nulo");

    if (!estaValido(atual)) {
        throw new TokenRecuperacaoSenhaInvalidoException("Token inválido");
    }

    this.utilizadoEm = atual;
}
}