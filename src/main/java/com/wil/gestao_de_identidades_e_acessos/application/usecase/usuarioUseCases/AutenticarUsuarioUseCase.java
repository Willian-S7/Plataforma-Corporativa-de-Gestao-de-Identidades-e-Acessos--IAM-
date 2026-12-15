package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AutenticarUsuarioInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.TokenSubject;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.TokenOutput;
import com.wil.gestao_de_identidades_e_acessos.application.port.PasswordHasherUsuario;
import com.wil.gestao_de_identidades_e_acessos.application.port.TokenGenerator;
import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioPendenteException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.CredenciaisInvalidasException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

@Service
public class AutenticarUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;
    private final PasswordHasherUsuario passwordHasherUsuario;
    private final VerificarBloqueioUsuarioUseCase verificarBloqueioUsuarioUseCase;
    private final RegistrarFalhaLoginUseCase registrarFalhaLoginUseCase;
    private final RegistrarLoginUseCase registrarLoginUseCase;
    private final TokenGenerator tokenGenerator;

    public AutenticarUsuarioUseCase (UsuarioRepository usuarioRepository,
        PasswordHasherUsuario passwordHasherUsuario,
        RegistrarLoginUseCase registrarLoginUseCase,
        RegistrarFalhaLoginUseCase registrarFalhaLoginUseCase,
        VerificarBloqueioUsuarioUseCase verificarBloqueioUsuarioUseCase,
        TokenGenerator tokenGenerator) {

        this.usuarioRepository = usuarioRepository;
        this.passwordHasherUsuario = passwordHasherUsuario;
        this.verificarBloqueioUsuarioUseCase = verificarBloqueioUsuarioUseCase;
        this.registrarFalhaLoginUseCase = registrarFalhaLoginUseCase;
        this.registrarLoginUseCase = registrarLoginUseCase;
        this.tokenGenerator = tokenGenerator;
    }

    //metodo sera sem Transactional
    public TokenOutput autenticarUsuario(AutenticarUsuarioInput input) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(input.email()).orElseThrow(() -> new CredenciaisInvalidasException("Email ou senha inválidos"));

        switch (usuario.getStatus()) {
            case ATIVO:
                break;
            case BLOQUEADO:
                usuario = verificarBloqueioUsuarioUseCase.verificarBloqueioPorTempo(usuario.getId());
                break;
            case INATIVO:
                throw new UsuarioInativoException("Usuário inativo");
            case PENDENTE_ATIVACAO:
                throw new UsuarioPendenteException("Usuário ainda pendente ativação");
        }

        if(passwordHasherUsuario.matches(input.senha(), usuario.getSenhaHash())) {
            registrarLoginUseCase.registrarLogin(usuario.getId());
        } else {
            registrarFalhaLoginUseCase.registrarFalha(usuario.getId());
            throw new CredenciaisInvalidasException("Email ou senha inválidos");
        }

        Set<String> rolesDadas = new HashSet<String>();

        Set<String> permissoesDadas = new HashSet<String>();

        TokenSubject subject = new TokenSubject(usuario.getId(), rolesDadas, permissoesDadas
        );

        TokenOutput token = tokenGenerator.gerar(subject);

        return token;
    }
}
