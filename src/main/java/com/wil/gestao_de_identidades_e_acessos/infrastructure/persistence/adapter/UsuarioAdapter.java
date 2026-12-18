package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoNotFoundException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioEmailJaExisteException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioNotFoundException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.GrupoEntity;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.UsuarioEntity;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper.UsuarioMapper;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository.GrupoJpaRepository;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository.UsuarioJpaRepository;

@Repository
public class UsuarioAdapter implements UsuarioRepository {

    private final UsuarioJpaRepository jpaRepository;
    private final UsuarioMapper mapper;
    private final GrupoJpaRepository grupoJpaRepository;

    public UsuarioAdapter(UsuarioJpaRepository jpaRepository, UsuarioMapper mapper, GrupoJpaRepository grupoJpaRepository) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
        this.grupoJpaRepository = grupoJpaRepository;
    }

    @Override
    @Transactional
    public Usuario save(Usuario usuario) {

        try{
            UsuarioEntity entity;

        if(usuario.getId() == null) {
            entity = mapper.toEntity(usuario);

        } else {
            entity = jpaRepository.findById(usuario.getId()).orElseThrow(()-> new UsuarioNotFoundException("Usuário não encotrado"));

            mapper.atualizarEntity(usuario, entity);
        }

        UsuarioEntity salvo = jpaRepository.saveAndFlush(entity);
        return mapper.toDomain(salvo);

        } catch (DataIntegrityViolationException exception) {
            if (violouUnicidade(exception)) {
                throw new UsuarioEmailJaExisteException("Email já cadastrado");
            } 
        throw exception;
        }
    }

    private boolean violouUnicidade(Throwable exception) {
        Throwable causa = exception;

        while (causa != null) {
            if (causa instanceof ConstraintViolationException violation) {
                return "usuario_email_key".equals(violation.getConstraintName());
            }
            causa = causa.getCause();
        }
        return false;
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        return jpaRepository.findById(id).map(usuario -> mapper.toDomain(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> findByEmailIgnoreCase(String email) {
        return jpaRepository.findByEmailIgnoreCase(email).map(usuario -> mapper.toDomain(usuario));
    }

    @Override
    public List<Usuario> findAll() {
        return jpaRepository.findAll().stream().map(usuario -> mapper.toDomain(usuario)).toList();
    }

    @Override
    public boolean existsByEmailIgnoreCase(String email) {
        return jpaRepository.existsByEmailIgnoreCase(email);
    }

    @Override
    public boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id) {
        return jpaRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
    }

    @Override
    public Optional<Usuario> findByIdForUpdate(Long id){
        return jpaRepository.findByIdForUpdate(id).map(usuario -> mapper.toDomain(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> findByIdWithGroups(Long id) {
        return jpaRepository.findByIdWithGroups(id).map(usuario -> mapper.toDomainWithGroups(usuario));
    }

    @Override
    @Transactional
    public void adicionarGrupo(Long usuarioId, Long grupoId) {
        UsuarioEntity usuario = jpaRepository.findById(usuarioId)
            .orElseThrow(() -> new UsuarioNotFoundException("Usuário não encontrado"));
        GrupoEntity grupo = grupoJpaRepository.findById(grupoId).orElseThrow(() -> new GrupoNotFoundException("Grupo não encontrado"));

        usuario.getGrupos().add(grupo);
    }

    @Override
    @Transactional
    public void removerGrupo(Long usuarioId, Long grupoId) {
        UsuarioEntity usuario = jpaRepository.findById(usuarioId)
            .orElseThrow(() -> new UsuarioNotFoundException("Usuário não encontrado"));

        usuario.getGrupos().removeIf(grupo -> grupo.getId().equals(grupoId));
    }

    @Override
    public boolean existsByIdAndGruposId(Long usuarioId, Long grupoId) {
        return jpaRepository.existsByIdAndGruposId(usuarioId, grupoId);
    }
}
