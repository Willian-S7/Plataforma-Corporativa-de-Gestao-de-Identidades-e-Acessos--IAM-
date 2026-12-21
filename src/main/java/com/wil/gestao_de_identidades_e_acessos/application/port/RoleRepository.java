package com.wil.gestao_de_identidades_e_acessos.application.port;

import java.util.List;
import java.util.Optional;

import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;

public interface RoleRepository {

    Role save(Role role);

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);
    
    List<Role> findAllWithPermissoes();

    Optional<Role> findByIdWithPermissions(Long id);

    Optional<Role> findByCodigo(String codigo);
}
