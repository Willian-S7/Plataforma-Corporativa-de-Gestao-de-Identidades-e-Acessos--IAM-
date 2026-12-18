package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table (name = "usuario")
public class UsuarioEntity {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (nullable = false, length = 150)
    private String nome;

    @Column (nullable = false, length = 150, unique = true)
    private String email;

    @Column (name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    @Enumerated (EnumType.STRING) 
    @Column (nullable = false, length = 30)
    private StatusUsuario status;

    @Column (name = "tentativas_falhas", nullable = false)
    private int tentativasFalhas;

    @Column (name = "bloqueado_ate")
    private Instant bloqueadoAte;

    @Column (name = "data_criacao", nullable = false)
    private Instant dataCriacao;

    @Column (name = "data_atualizacao", nullable = false)
    private Instant dataAtualizacao;

    @Column (name = "departamento_id", nullable = false)
    private Long departamentoId;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "usuario_grupo", joinColumns = @JoinColumn(name = "usuario_id"), inverseJoinColumns = @JoinColumn(name = "grupo_id"))
    private Set<GrupoEntity> grupos = new HashSet<>();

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
    public Set<GrupoEntity> getGrupos() {
        return grupos;
    }
    public void setGrupos(Set<GrupoEntity> grupos) {
        this.grupos = grupos;
    }

    public UsuarioEntity() {
    }

}

