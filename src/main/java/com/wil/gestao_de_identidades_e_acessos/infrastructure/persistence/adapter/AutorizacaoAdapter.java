package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.adapter;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.wil.gestao_de_identidades_e_acessos.application.port.AutorizacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository.AutorizacaoJpaRepository;

@Repository
public class AutorizacaoAdapter implements AutorizacaoRepository{

    private final AutorizacaoJpaRepository autorizacaoJpaRepository;

    public AutorizacaoAdapter (AutorizacaoJpaRepository autorizacaoJpaRepository) {
        this.autorizacaoJpaRepository = autorizacaoJpaRepository;
    }

    @Override
    public Set<String> buscarRolesPorUsuarioId(Long usuarioId) {
        return autorizacaoJpaRepository.buscarRolesPorUsuarioId(usuarioId);
    }

    @Override
    public Set<String> buscarPermissoesPorUsuarioId(Long usuarioId) {
        return autorizacaoJpaRepository.buscarPermissoesPorUsuarioId(usuarioId)
        .stream().map(permissao -> permissao.name()).collect(Collectors.toSet());
    }

}
