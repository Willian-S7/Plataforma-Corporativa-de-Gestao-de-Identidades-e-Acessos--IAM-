package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.UsuarioEntity;

@Component 
public class UsuarioMapper {

    private final GrupoMapper grupoMapper;

    public UsuarioMapper(GrupoMapper grupoMapper) {
        this.grupoMapper = grupoMapper;
    }

    public UsuarioEntity toEntity (Usuario usuario) {
        
        UsuarioEntity entity = new UsuarioEntity();

        entity.setId(usuario.getId());        
        entity.setDataCriacao(usuario.getDataCriacao());

        atualizarEntity(usuario, entity);

        return entity;
    }

    public void atualizarEntity(Usuario usuario, UsuarioEntity entity) {

        entity.setNome(usuario.getNome());
        entity.setEmail(usuario.getEmail());
        entity.setSenhaHash(usuario.getSenhaHash());
        entity.setStatus(usuario.getStatus());
        entity.setTentativasFalhas(usuario.getTentativasFalhas());
        entity.setBloqueadoAte(usuario.getBloqueadoAte());
        entity.setDataAtualizacao(usuario.getDataAtualizacao());
        entity.setDepartamentoId(usuario.getDepartamentoId());
    }

    public Usuario toDomain(UsuarioEntity entity){
        Usuario  usuario = new Usuario();

        usuario.setId(entity.getId());
        usuario.setNome(entity.getNome());
        usuario.setEmail(entity.getEmail());
        usuario.setSenhaHash(entity.getSenhaHash());
        usuario.setStatus(entity.getStatus());
        usuario.setTentativasFalhas(entity.getTentativasFalhas());
        usuario.setBloqueadoAte(entity.getBloqueadoAte());
        usuario.setDataCriacao(entity.getDataCriacao());
        usuario.setDataAtualizacao(entity.getDataAtualizacao());
        usuario.setDepartamentoId(entity.getDepartamentoId());

        return usuario;
    }

    public Usuario toDomainWithGroups(UsuarioEntity entity) {
        Usuario usuario = toDomain(entity);

        Set<Grupo> grupos = entity.getGrupos().stream().map(grupo -> grupoMapper.toDomain(grupo)).collect(Collectors.toSet());

        usuario.setGrupos(grupos);

        return usuario;
    }

}
