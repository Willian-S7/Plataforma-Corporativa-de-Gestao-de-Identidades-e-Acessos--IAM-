package com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases;

import java.time.Instant;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.CriarRoleInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.RoleRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleCodigoInvalidoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleJaExistenteException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;

import jakarta.transaction.Transactional;

@Service
public class CriarRoleUseCase {

    private final RoleRepository roleRepository;

    public CriarRoleUseCase(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Transactional
    public Role criarRole(CriarRoleInput input) {
        Role role = new Role();

        String codigo = input.codigo().strip().toUpperCase(Locale.ROOT);

        if(roleRepository.existsByCodigo(codigo)) {
            throw new RoleJaExistenteException("Role já cadastrado");
        }

        if(!codigo.matches("^[A-Z0-9_]+$")) {
            throw new RoleCodigoInvalidoException("Codigo invalido");
        }
        
        role.setCodigo(codigo);
        role.setNome(input.nome());
        role.setDescricao(input.descricao());
        role.setAtivo(true);
        role.setDataCriacao(Instant.now());

        return roleRepository.save(role);
    }

}
