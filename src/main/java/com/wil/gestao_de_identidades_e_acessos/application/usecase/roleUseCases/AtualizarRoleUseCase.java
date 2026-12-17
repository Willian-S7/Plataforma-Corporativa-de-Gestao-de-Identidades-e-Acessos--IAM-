package com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases;

import java.util.Locale;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AtualizarRoleInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.RoleRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleCodigoInvalidoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleInativaException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleJaExistenteException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;

import jakarta.transaction.Transactional;

@Service
public class AtualizarRoleUseCase {

    private final RoleRepository roleRepository;
    private final BuscarRoleUseCase buscarRoleUseCase;

    public AtualizarRoleUseCase(RoleRepository roleRepository, BuscarRoleUseCase buscarRoleUseCase) {
        this.roleRepository = roleRepository;
        this.buscarRoleUseCase = buscarRoleUseCase;
    }

    @Transactional
    public Role atualizarRole(AtualizarRoleInput input) {
        Role role = buscarRoleUseCase.buscarRole(input.id());

        String codigo = input.codigo().strip().toUpperCase(Locale.ROOT);

        if (!role.isAtivo()) {
            throw new RoleInativaException("Role inativa");
        }

        if (roleRepository.existsByCodigoAndIdNot(codigo, input.id())){
            throw new RoleJaExistenteException("Role já existente");
        }

        if(!codigo.matches("^[A-Z0-9_]+$")) {
            throw new RoleCodigoInvalidoException("Codigo invalido");
        }

        role.setCodigo(codigo);
        role.setNome(input.nome());
        role.setDescricao(input.descricao());

        return roleRepository.save(role);
    }
}
