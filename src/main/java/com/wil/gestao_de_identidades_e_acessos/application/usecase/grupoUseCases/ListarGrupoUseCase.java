package com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases;

import java.util.List;

import com.wil.gestao_de_identidades_e_acessos.application.port.GrupoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;

public class ListarGrupoUseCase {

    private final GrupoRepository grupoRepository;

    public ListarGrupoUseCase(GrupoRepository grupoRepository) {
        this.grupoRepository = grupoRepository;
    }

    public List<Grupo> listarGrupos () {
        return grupoRepository.findAllWithRolesAndPermissions();
    }

}
