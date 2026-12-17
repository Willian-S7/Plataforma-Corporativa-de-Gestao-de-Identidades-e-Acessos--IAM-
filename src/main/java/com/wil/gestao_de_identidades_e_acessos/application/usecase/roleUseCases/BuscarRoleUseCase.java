package com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.RoleRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleNaoEncontradaException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;

@Service
public class BuscarRoleUseCase {

    private final RoleRepository roleRepository;

    public BuscarRoleUseCase(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Role buscarRole(Long id) {
        return roleRepository.findByIdWithPermissions(id).orElseThrow(() -> new RoleNaoEncontradaException("Role não encontrada"));
    }

}
