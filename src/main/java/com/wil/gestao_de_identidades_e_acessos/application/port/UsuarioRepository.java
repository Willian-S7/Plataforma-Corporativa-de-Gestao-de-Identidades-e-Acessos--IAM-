package com.wil.gestao_de_identidades_e_acessos.application.port;

import java.util.List;
import java.util.Optional;

import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

public interface UsuarioRepository {

    Usuario save(Usuario usuario);

    Optional<Usuario> findById(Long id);

    List<Usuario> findAll();

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    Optional<Usuario> findByIdForUpdate(Long id);

    Optional<Usuario> findByIdWithGroups(Long id);

    void adicionarGrupo(Long usuarioId, Long grupoId);

    void removerGrupo(Long usuarioId, Long grupoId);

    boolean existsByIdAndGruposId(Long usuarioId, Long grupoId);
}
