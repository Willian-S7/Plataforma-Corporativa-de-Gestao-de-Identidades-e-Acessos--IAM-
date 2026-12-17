package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.util.List;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

@Service
public class ListarUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;

    public ListarUsuarioUseCase (UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll().stream().toList();
    }

}
