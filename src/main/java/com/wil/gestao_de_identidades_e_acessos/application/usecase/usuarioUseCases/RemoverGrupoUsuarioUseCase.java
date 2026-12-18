package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoNaoAtribuidoUsuarioException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioNotFoundException;

import jakarta.transaction.Transactional;

@Service
public class RemoverGrupoUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;
    public RemoverGrupoUsuarioUseCase(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }
    
    @Transactional
    public void removerGrupo(Long usuarioId, Long grupoId) {

        usuarioRepository.findByIdForUpdate(usuarioId)
            .orElseThrow(() -> new UsuarioNotFoundException("Usuário não encontrado"));

        if(!usuarioRepository.existsByIdAndGruposId(usuarioId, grupoId)){
            throw new GrupoNaoAtribuidoUsuarioException("Usuário não pertence ao grupo");
        }

        usuarioRepository.removerGrupo(usuarioId, grupoId);
    }
}
