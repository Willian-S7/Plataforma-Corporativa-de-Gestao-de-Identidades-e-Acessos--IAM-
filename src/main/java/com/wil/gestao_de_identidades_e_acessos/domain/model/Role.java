package com.wil.gestao_de_identidades_e_acessos.domain.model;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.Permissao;

public class Role {

    private Long id;
    private String codigo;
    private String nome;
    private String descricao;
    private boolean ativo;
    private Instant dataCriacao;
    private Set<Permissao> permissoes = new HashSet<>();
    
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getCodigo() {
        return codigo;
    }
    public void setCodigo(String codigo) {
        this.codigo = codigo;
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
    public void setDataCriacao(Instant dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
    public Set<Permissao> getPermissoes() {
        return permissoes;
    }
    public void setPermissoes(Set<Permissao> permissoes) {
        this.permissoes = permissoes;
    }

    public Role() {
    }
    

    
}
