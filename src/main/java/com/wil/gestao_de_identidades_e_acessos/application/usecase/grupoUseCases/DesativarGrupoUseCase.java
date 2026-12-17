package com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.GrupoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;

import jakarta.transaction.Transactional;

@Service
public class DesativarGrupoUseCase {

    private final GrupoRepository grupoRepository;
    private final BuscarGrupoUseCase buscarGrupoUseCase;

    public DesativarGrupoUseCase(GrupoRepository grupoRepository, BuscarGrupoUseCase buscarGrupoUseCase) {
        this.grupoRepository = grupoRepository;
        this.buscarGrupoUseCase = buscarGrupoUseCase;
    }

    @Transactional
    public Grupo desativarGrupo(Long id){
        Grupo grupo = buscarGrupoUseCase.buscarGrupoPorId(id);

        if(!grupo.isAtivo()) {
            throw new GrupoInativoException("Grupo já inativo");
        }

        grupo.setAtivo(false);
        return grupoRepository.save(grupo);
    }
}
