package com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases;

import java.util.List;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.RoleRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;

@Service
public class ListarRoleUseCase {

    private final RoleRepository roleRepository;

    public ListarRoleUseCase(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public List<Role> listarRole() {
        return roleRepository.findAllWithPermissoes();
    }
}
