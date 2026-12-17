package com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.RoleRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.Permissao;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.PermissaoNaoAtribuidaException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleInativaException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;

import jakarta.transaction.Transactional;

@Service
public class AdicionarPermissaoRoleUseCase {

    private final BuscarRoleUseCase buscarRoleUseCase;
    private final RoleRepository roleRepository;

    public AdicionarPermissaoRoleUseCase(BuscarRoleUseCase buscarRoleUseCase, RoleRepository roleRepository) {
        this.buscarRoleUseCase = buscarRoleUseCase;
        this.roleRepository = roleRepository;
    }

    @Transactional
    public Role adicionarPermissao(Long roleId, Permissao permissao) {

        Role role = buscarRoleUseCase.buscarRole(roleId);

        if (!role.isAtivo()) {
        throw new RoleInativaException("Role inativa");
        }

        if (!role.getPermissoes().contains(permissao)) {
            throw new PermissaoNaoAtribuidaException("Role não possui essa permissão");
        }

        role.getPermissoes().remove(permissao);

        return roleRepository.save(role);
    }
}
