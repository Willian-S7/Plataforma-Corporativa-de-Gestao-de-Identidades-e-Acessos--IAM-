package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.BuscarGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoJaAtribuidoUsuarioException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioNotFoundException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

import jakarta.transaction.Transactional;

@Service
public class AdicionarGrupoUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;
    private final BuscarGrupoUseCase buscarGrupoUseCase;
    public AdicionarGrupoUsuarioUseCase(UsuarioRepository usuarioRepository, BuscarGrupoUseCase buscarGrupoUseCase) {
        this.usuarioRepository = usuarioRepository;
        this.buscarGrupoUseCase = buscarGrupoUseCase;
    }
    @Transactional
    public void adicionarGrupo(Long usuarioId, Long grupoId) {

        Usuario usuario = usuarioRepository.findByIdForUpdate(usuarioId)
            .orElseThrow(() -> new UsuarioNotFoundException("Usuário não encontrado"));
        Grupo grupo = buscarGrupoUseCase.buscarGrupoPorId(grupoId);

        if(usuario.getStatus() != StatusUsuario.ATIVO) {
            throw new UsuarioInativoException("Usuário não está ativo");
        }

        if(!grupo.isAtivo()) {
            throw new GrupoInativoException("Grupo inativo");
        }

        if(usuarioRepository.existsByIdAndGruposId(usuarioId, grupoId)){
            throw new GrupoJaAtribuidoUsuarioException("Usuário já pertence ao grupo");
        }

        usuarioRepository.adicionarGrupo(usuarioId, grupoId);
    }
}
