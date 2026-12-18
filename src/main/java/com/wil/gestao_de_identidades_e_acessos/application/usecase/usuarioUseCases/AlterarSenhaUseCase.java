package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AlterarSenhaInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.PasswordHasherUsuario;
import com.wil.gestao_de_identidades_e_acessos.application.port.SessaoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.SenhaAtualIncorretaException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioNotFoundException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

import jakarta.transaction.Transactional;

@Service
public class AlterarSenhaUseCase {

    private final PasswordHasherUsuario passwordHasherUsuario;
    private final UsuarioRepository usuarioRepository;
    private final SessaoAutenticacaoRepository sessaoAutenticacaoRepository;
    private final int limiteTentativas;
    private final Duration duracaoBloqueio;

    public AlterarSenhaUseCase(PasswordHasherUsuario passwordHasherUsuario, UsuarioRepository usuarioRepository, SessaoAutenticacaoRepository sessaoAutenticacaoRepository,
    @Value("${iam.autenticacao.limite-tentativas}")int limiteTentativas, 
    @Value("${iam.autenticacao.duracao-bloqueio}") Duration duracaoBloqueio) {
        this.passwordHasherUsuario = passwordHasherUsuario;
        this.usuarioRepository = usuarioRepository;
        this.sessaoAutenticacaoRepository = sessaoAutenticacaoRepository;
        this.limiteTentativas = limiteTentativas;
        this.duracaoBloqueio = duracaoBloqueio;
    }

    @Transactional(dontRollbackOn = SenhaAtualIncorretaException.class)
    public void alterarSenha(AlterarSenhaInput input) {

        Usuario usuario = usuarioRepository.findByIdForUpdate(input.usuarioId()).orElseThrow(() -> new UsuarioNotFoundException("Usuário não encontrado"));

        if(usuario.getStatus() != StatusUsuario.ATIVO) {
            throw new UsuarioInativoException("Usuário não ativo");
        }

        if (!passwordHasherUsuario.matches(input.senhaAtual(), usuario.getSenhaHash())) {
            throw new SenhaAtualIncorretaException("Senha inválida");
        }
    }
}
