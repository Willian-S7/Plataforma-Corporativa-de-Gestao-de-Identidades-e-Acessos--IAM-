package com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.GrupoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases.BuscarRoleUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleNaoEncontradaException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;

import jakarta.transaction.Transactional;

@Service
public class RemoverRoleGrupoUseCase {

    private final BuscarGrupoUseCase buscarGrupoUseCase;
    private final GrupoRepository grupoRepository;

    public RemoverRoleGrupoUseCase(BuscarGrupoUseCase buscarGrupoUseCase, GrupoRepository grupoRepository, BuscarRoleUseCase buscarRoleUseCase) {
        this.buscarGrupoUseCase = buscarGrupoUseCase;
        this.grupoRepository = grupoRepository;
    }

    @Transactional
    public Grupo removerRole(Long grupoId, Long roleId){
        Grupo grupo = buscarGrupoUseCase.buscarGrupoPorId(grupoId);

        boolean removido = grupo.getRoles().removeIf(grupoRole -> grupoRole.getId().equals(roleId));

        if (!removido) {
        throw new RoleNaoEncontradaException("Role não encontrada no grupo");
        }

        return grupoRepository.save(grupo);
    }

}
