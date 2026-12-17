package com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases;

import java.util.List;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.GrupoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;

@Service
public class ListarGrupoUseCase {

    private final GrupoRepository grupoRepository;

    public ListarGrupoUseCase(GrupoRepository grupoRepository) {
        this.grupoRepository = grupoRepository;
    }

    public List<Grupo> listarGrupos () {
        return grupoRepository.findAllWithRolesAndPermissions();
    }

}
