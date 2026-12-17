package com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.GrupoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoAtivoException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;

import jakarta.transaction.Transactional;

@Service
public class AtivarGrupoUseCase {

    private final GrupoRepository grupoRepository;
    private final BuscarGrupoUseCase buscarGrupoUseCase;

    public AtivarGrupoUseCase(GrupoRepository grupoRepository, BuscarGrupoUseCase buscarGrupoUseCase) {
        this.grupoRepository = grupoRepository;
        this.buscarGrupoUseCase = buscarGrupoUseCase;
    }

    @Transactional
    public Grupo ativarGrupo(Long id){
        Grupo grupo = buscarGrupoUseCase.buscarGrupoPorId(id);

        if(grupo.isAtivo()) {
            throw new GrupoAtivoException("Grupo já ativo");
        }

        grupo.setAtivo(true);
        return grupoRepository.save(grupo);
    }

}
