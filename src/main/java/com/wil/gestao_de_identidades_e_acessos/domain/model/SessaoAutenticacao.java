package com.wil.gestao_de_identidades_e_acessos.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.SessaoInvalidaException;

public class SessaoAutenticacao {

    private UUID id;
    private Long usuarioId;
    private Instant criadaEm;
    private Instant ultimoUsoEm;
    private Instant expiraEm;
    private Instant revogadaEm;

    public UUID getId() {
        return id;
    }
    public Long getUsuarioId() {
        return usuarioId;
    }
    public Instant getCriadaEm() {
        return criadaEm;
    }
    public Instant getUltimoUsoEm() {
        return ultimoUsoEm;
    }
    public Instant getExpiraEm() {
        return expiraEm;
    }
    public Instant getRevogadaEm() {
        return revogadaEm;
    }

    public SessaoAutenticacao(UUID id, Long usuarioId, Instant criadaEm, Instant ultimoUsoEm, Instant expiraEm) {

        Objects.requireNonNull(id, "id não pode ser nulo");
        Objects.requireNonNull(usuarioId, "usuarioId não pode ser nulo");
        Objects.requireNonNull(criadaEm, "criadaEm não pode ser nulo");
        Objects.requireNonNull(ultimoUsoEm, "ultimoUsoEm não pode ser nulo");
        Objects.requireNonNull(expiraEm, "expiraEm não pode ser nulo");

        garantirExpiracaoPosCriacao(criadaEm, expiraEm);
        garantirUltimoUsoPosCriacao(criadaEm, ultimoUsoEm);
        this.id = id;
        this.usuarioId = usuarioId;
        this.criadaEm = criadaEm;
        this.ultimoUsoEm = ultimoUsoEm;
        this.expiraEm = expiraEm;
    }
    
    //Construtor com revogar
    public SessaoAutenticacao(UUID id, Long usuarioId, Instant criadaEm, Instant ultimoUsoEm, Instant expiraEm, Instant revogadaEm) {

        Objects.requireNonNull(id, "id não pode ser nulo");
        Objects.requireNonNull(usuarioId, "usuarioId não pode ser nulo");
        Objects.requireNonNull(criadaEm, "criadaEm não pode ser nulo");
        Objects.requireNonNull(ultimoUsoEm, "ultimoUsoEm não pode ser nulo");
        Objects.requireNonNull(expiraEm, "expiraEm não pode ser nulo");

        garantirExpiracaoPosCriacao(criadaEm, expiraEm);
        garantirUltimoUsoPosCriacao(criadaEm, ultimoUsoEm);
        this.id = id;
        this.usuarioId = usuarioId;
        this.criadaEm = criadaEm;
        this.ultimoUsoEm = ultimoUsoEm;
        this.expiraEm = expiraEm;
        this.revogadaEm = revogadaEm;
    }


    protected SessaoAutenticacao() {      
    }

    private void garantirExpiracaoPosCriacao(Instant criadaEm, Instant expiraEm) {
        if (!criadaEm.isBefore(expiraEm)) {
            throw new SessaoInvalidaException("Sessão invalidada");
        }
    }

    private void garantirUltimoUsoPosCriacao(Instant criadaEm, Instant ultimoUsoEm) {
        if (ultimoUsoEm.isBefore(criadaEm)) {
            throw new SessaoInvalidaException("Último uso não pode ser anterior à criação");
        }
    }

    public boolean estaExpirada(Instant atual) {
        Objects.requireNonNull(atual, "Instant atual não pode ser nulo");

        return !atual.isBefore(expiraEm);
    }

    public boolean estaRevogada() {
        return revogadaEm != null;
    }

    public boolean estaAtiva(Instant atual) {
        return !estaExpirada(atual) && !estaRevogada();
    }

    public void revogar(Instant atual) {
        Objects.requireNonNull(atual, "Instant atual não pode ser nulo");

        if (estaRevogada()) {
            throw new SessaoInvalidaException("Sessão já revogada");
        }

        if (atual.isBefore(criadaEm) || atual.isBefore(ultimoUsoEm)) {
            throw new SessaoInvalidaException("Data de utilização inválida");
        }

        this.revogadaEm = atual;
    }

    public void registrarUso(Instant atual) {
        Objects.requireNonNull(atual, "Instant atual não pode ser nulo");

        if(!estaAtiva(atual)) {
            throw new SessaoInvalidaException("Sessão não está ativa");
        }

        if  (atual.isBefore(ultimoUsoEm)) {
            throw new SessaoInvalidaException("Data de utilização inválida");
        }

        this.ultimoUsoEm = atual;
    }
}

