package com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.GrupoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases.BuscarRoleUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleInativaException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleJaExistenteException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;

import jakarta.transaction.Transactional;

@Service
public class AdicionarRoleGrupoUseCase {
    private final BuscarGrupoUseCase buscarGrupoUseCase;
    private final GrupoRepository grupoRepository;
    private final BuscarRoleUseCase buscarRoleUseCase;

    public AdicionarRoleGrupoUseCase(BuscarGrupoUseCase buscarGrupoUseCase, GrupoRepository grupoRepository, BuscarRoleUseCase buscarRoleUseCase) {
        this.buscarGrupoUseCase = buscarGrupoUseCase;
        this.grupoRepository = grupoRepository;
        this.buscarRoleUseCase = buscarRoleUseCase;
    }

    @Transactional
    public Grupo adicionarRole(Long grupoId, Long roleId){
        Grupo grupo = buscarGrupoUseCase.buscarGrupoPorId(grupoId);
        Role role = buscarRoleUseCase.buscarRole(roleId);

        if(!grupo.isAtivo()) {
            throw new GrupoInativoException("Grupo inativo");
        }
        
        if (!role.isAtivo()) {
            throw new RoleInativaException("Role inativa");
        }

        if(grupo.getRoles().stream().anyMatch(grupoRole -> grupoRole.getId().equals(roleId))) {
            throw new RoleJaExistenteException("Role já adicionada");
        }

        grupo.getRoles().add(role);
        return grupoRepository.save(grupo);
    }

}
