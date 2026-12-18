package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.SessaoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioNotFoundException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

import jakarta.transaction.Transactional;

@Service
public class DesativarUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;
    private final SessaoAutenticacaoRepository sessaoAutenticacaoRepository;

    public DesativarUsuarioUseCase(UsuarioRepository usuarioRepository, SessaoAutenticacaoRepository sessaoAutenticacaoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.sessaoAutenticacaoRepository = sessaoAutenticacaoRepository;
    }

    @Transactional
    public Usuario desativarUsuario (Long id) {
        Usuario usuario = usuarioRepository.findByIdForUpdate(id).orElseThrow(() -> new UsuarioNotFoundException("Usuário não encontrado"));

        if (usuario.getStatus() == StatusUsuario.INATIVO){
            throw new UsuarioInativoException("Usuário já inativo");
        }

        usuario.setStatus(StatusUsuario.INATIVO);
        usuario.setDataAtualizacao(Instant.now());

        usuarioRepository.save(usuario);

        sessaoAutenticacaoRepository.revogarSessoesAtivasPorUsuario(usuario.getId(), Instant.now());
        return usuario;
    }
}
