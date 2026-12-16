package com.wil.gestao_de_identidades_e_acessos.domain.model;

import java.time.Instant;

public class Grupo {

    private Long id;
    private String nome;
    private String descricao;
    private boolean ativo;
    private Instant dataCriacao;
    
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
    public String getDescricao() {
        return descricao;
    }
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
    public boolean isAtivo() {
        return ativo;
    }
    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
    public Instant getDataCriacao() {
        return dataCriacao;
    }
    public void setDataCriacao(Instant data_criacao) {
        this.dataCriacao = data_criacao;
    }

    public Grupo(Long id, String nome, String descricao, boolean ativo, Instant dataCriacao) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.ativo = ativo;
        this.dataCriacao = dataCriacao;
    }

    protected Grupo() {
    }
}
