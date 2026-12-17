package com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.RoleRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleJaInativaException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;

import jakarta.transaction.Transactional;

@Service
public class DesativarRoleUseCase {
    
    private final RoleRepository roleRepository;
    private final BuscarRoleUseCase buscarRoleUseCase;

    public DesativarRoleUseCase(RoleRepository roleRepository, BuscarRoleUseCase buscarRoleUseCase) {
        this.roleRepository = roleRepository;
        this.buscarRoleUseCase = buscarRoleUseCase;
    }

    @Transactional
    public Role desativarRole(Long id) {
        Role role = buscarRoleUseCase.buscarRole(id);
        if(!role.isAtivo()) {
            throw new RoleJaInativaException("Role já inativa");
        }

        role.setAtivo(false);
        return roleRepository.save(role);
    }
}
