package com.wil.gestao_de_identidades_e_acessos.domain.model;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;

public class Usuario {

    private Long id;
    private String nome;
    private String email;
    private String senhaHash;
    private StatusUsuario status;
    private int tentativasFalhas;
    private Instant bloqueadoAte;
    private Instant dataCriacao;
    private Instant dataAtualizacao;
    private Long departamentoId;

    private Set<Grupo> grupos = new HashSet<>();
    
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getNome() {
        return nome;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getSenhaHash() {
        return senhaHash;
    }
    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }
    public StatusUsuario getStatus() {
        return status;
    }
    public void setStatus(StatusUsuario status) {
        this.status = status;
    }
    public int getTentativasFalhas() {
        return tentativasFalhas;
    }
    public void setTentativasFalhas(int tentativasFalhas) {
        this.tentativasFalhas = tentativasFalhas;
    }
    public Instant getBloqueadoAte() {
        return bloqueadoAte;
    }
    public void setBloqueadoAte(Instant bloqueadoAte) {
        this.bloqueadoAte = bloqueadoAte;
    }
    public Instant getDataCriacao() {
        return dataCriacao;
    }
    public void setDataCriacao(Instant dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
    public Instant getDataAtualizacao() {
        return dataAtualizacao;
    }
    public void setDataAtualizacao(Instant dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }
    public Long getDepartamentoId() {
        return departamentoId;
    }
    public void setDepartamentoId(Long departamentoId) {
        this.departamentoId = departamentoId;
    }
    public Set<Grupo> getGrupos() {
        return grupos;
    }
    public void setGrupos(Set<Grupo> grupos) {
        this.grupos = grupos;
    }

    public Usuario() {
    }
}
