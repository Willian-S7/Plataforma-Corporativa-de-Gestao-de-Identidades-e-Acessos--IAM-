package com.wil.gestao_de_identidades_e_acessos.application.port;

import java.util.List;
import java.util.Optional;

import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;

public interface GrupoRepository {

    Grupo save(Grupo grupo);

    Optional<Grupo> findById(Long id);

    List<Grupo> findAll();

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}