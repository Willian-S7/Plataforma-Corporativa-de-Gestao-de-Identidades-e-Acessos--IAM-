package com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.RoleRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleJaAtivaException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;

import jakarta.transaction.Transactional;

@Service
public class AtivarRoleUseCase {

    private final RoleRepository roleRepository;
    private final BuscarRoleUseCase buscarRoleUseCase;

    public AtivarRoleUseCase(RoleRepository roleRepository, BuscarRoleUseCase buscarRoleUseCase) {
        this.roleRepository = roleRepository;
        this.buscarRoleUseCase = buscarRoleUseCase;
    }

    @Transactional
    public Role ativarRole(Long id) {
        Role role = buscarRoleUseCase.buscarRole(id);
        if(role.isAtivo()) {
            throw new RoleJaAtivaException("Role já ativa");
        }

        role.setAtivo(true);
        return roleRepository.save(role);
    }

}
