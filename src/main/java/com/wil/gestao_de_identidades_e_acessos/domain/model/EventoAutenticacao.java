package com.wil.gestao_de_identidades_e_acessos.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.observabilidadeException.EventoAutenticacaoIpOrigemException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.observabilidadeException.EventoAutenticacaoUserAgentException;

public class EventoAutenticacao {

    private final UUID id;
    private final Long usuarioId;
    private final UUID sessaoId;
    private final TipoEventoAutenticacao tipo;
    private final String ipOrigem;
    private final String userAgent;
    private final Instant criadoEm;
    
    public UUID getId() {
        return id;
    }
    public Long getUsuarioId() {
        return usuarioId;
    }
    public UUID getSessaoId() {
        return sessaoId;
    }
    public TipoEventoAutenticacao getTipo() {
        return tipo;
    }
    public String getIpOrigem() {
        return ipOrigem;
    }
    public String getUserAgent() {
        return userAgent;
    }
    public Instant getCriadoEm() {
        return criadoEm;
    }
    public EventoAutenticacao(UUID id, Long usuarioId, UUID sessaoId, TipoEventoAutenticacao tipo, String ipOrigem, String userAgent, Instant criadoEm) {

        Objects.requireNonNull(id, "id não pode ser nulo");
        Objects.requireNonNull(tipo, "tipo não pode ser nulo");
        Objects.requireNonNull(criadoEm, "criadoEm não pode ser nulo");

        if(userAgent != null && userAgent.length() > 512) {
            throw new EventoAutenticacaoUserAgentException("Limite do userAgent de 512 caracteres");
        }

        if(ipOrigem != null && ipOrigem.length() > 45){
            throw new EventoAutenticacaoIpOrigemException("Limite do ipOrigem de 45 caracteres");
        }

        this.id = id;
        this.usuarioId = usuarioId;
        this.sessaoId = sessaoId;
        this.tipo = tipo;
        this.ipOrigem = ipOrigem;
        this.userAgent = userAgent;
        this.criadoEm = criadoEm;
    }
}
