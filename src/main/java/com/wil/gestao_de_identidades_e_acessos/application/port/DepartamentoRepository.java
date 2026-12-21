package com.wil.gestao_de_identidades_e_acessos.application.port;

import java.util.List;
import java.util.Optional;

import com.wil.gestao_de_identidades_e_acessos.domain.model.Departamento;

public interface DepartamentoRepository {

    Departamento save(Departamento departamento);

    Optional<Departamento> findById(Long id);

    List<Departamento> findAll();

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    Optional<Departamento> findByNomeIgnoreCase(String nome);
}
