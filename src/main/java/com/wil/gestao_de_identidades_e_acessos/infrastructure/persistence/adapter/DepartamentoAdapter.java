package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.wil.gestao_de_identidades_e_acessos.application.port.DepartamentoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Departamento;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.DepartamentoEntity;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper.DepartamentoMapper;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository.DepartamentoJpaRepository;

@Repository 
public class DepartamentoAdapter implements DepartamentoRepository {

    private final DepartamentoJpaRepository jpaRepository;
    private final DepartamentoMapper mapper;

    public DepartamentoAdapter(DepartamentoJpaRepository jpaRepository, DepartamentoMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Departamento save(Departamento departamento) {

        DepartamentoEntity entity =  mapper.toEntity(departamento);

        DepartamentoEntity salvo = jpaRepository.save(entity);

        return mapper.toDomain(salvo);
    }

    @Override
    public Optional<Departamento> findById(Long id) {
        return jpaRepository.findById(id).map(departamento -> mapper.toDomain(departamento));
    }

    @Override
    public List<Departamento> findAll() {
        return jpaRepository.findAll().stream().map(departamento -> mapper.toDomain(departamento)).toList();
    }

    @Override
    public boolean  existsByNomeIgnoreCase(String nome) {
        return jpaRepository.existsByNomeIgnoreCase(nome);
    }

    @Override 
    public boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id) {
        return jpaRepository.existsByNomeIgnoreCaseAndIdNot(nome, id);
    }

    @Override
    public Optional<Departamento> findByNomeIgnoreCase(String nome) {
        return jpaRepository.findByNomeIgnoreCase(nome).map(departamento -> mapper.toDomain(departamento));
    }
}
