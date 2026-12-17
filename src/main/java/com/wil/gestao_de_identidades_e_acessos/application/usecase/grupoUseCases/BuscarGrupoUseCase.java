package com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.GrupoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoNotFoundException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;

@Service
public class BuscarGrupoUseCase {

    private final GrupoRepository grupoRepository;

    public BuscarGrupoUseCase (GrupoRepository grupoRepository) {
        this.grupoRepository = grupoRepository;
    }

    public Grupo buscarGrupoPorId(Long id) {
        return grupoRepository.findByIdWithRolesAndPermissions(id).orElseThrow(() -> new GrupoNotFoundException("Grupo não encontrado"));
    }

}
