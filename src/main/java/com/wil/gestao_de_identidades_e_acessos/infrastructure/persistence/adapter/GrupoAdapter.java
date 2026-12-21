package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.wil.gestao_de_identidades_e_acessos.application.port.GrupoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.GrupoEntity;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper.GrupoMapper;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository.GrupoJpaRepository;

@Repository
public class GrupoAdapter implements GrupoRepository{

    private final GrupoJpaRepository grupoJpaRepository;
    private final GrupoMapper grupoMapper;

    public GrupoAdapter(GrupoJpaRepository grupoJpaRepository, GrupoMapper grupoMapper) {
        this.grupoJpaRepository = grupoJpaRepository;
        this.grupoMapper = grupoMapper;
    }

    @Override
    public Grupo save(Grupo grupo) {
        
        GrupoEntity entity = grupoMapper.toEntity(grupo);
        GrupoEntity salvo = grupoJpaRepository.save(entity);

        return grupoMapper.toDomain(salvo);
    }

    @Override
    public Optional<Grupo> findByIdWithRolesAndPermissions(Long id) {
        return grupoJpaRepository.findByIdWithRolesAndPermissions(id).map(grupo -> grupoMapper.toDomain(grupo));
    }

    @Override
    public List<Grupo> findAllWithRolesAndPermissions() {
        return grupoJpaRepository.findAllWithRolesAndPermissions().stream().map(grupo -> grupoMapper.toDomain(grupo)).toList();
    }

    @Override
    public boolean existsByNomeIgnoreCase(String nome) {
        return grupoJpaRepository.existsByNomeIgnoreCase(nome);
    }

    @Override
    public boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id) {
        return grupoJpaRepository.existsByNomeIgnoreCaseAndIdNot(nome, id);
    }

    @Override
    public Optional<Grupo> findByNomeIgnoreCase(String nome) {
        return grupoJpaRepository.findByNomeIgnoreCase(nome).map(grupo -> grupoMapper.toDomain(grupo));
    }


}
