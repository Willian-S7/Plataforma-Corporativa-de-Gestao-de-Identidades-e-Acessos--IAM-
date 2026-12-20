package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AutenticarUsuarioInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarEventoAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.AutenticarUsuarioOutput;
import com.wil.gestao_de_identidades_e_acessos.application.port.PasswordHasherUsuario;
import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioPendenteException;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.CredenciaisInvalidasException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioBloqueadoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

@Service
public class AutenticarUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;
    private final PasswordHasherUsuario passwordHasherUsuario;
    private final VerificarBloqueioUsuarioUseCase verificarBloqueioUsuarioUseCase;
    private final RegistrarFalhaLoginUseCase registrarFalhaLoginUseCase;
    private final RegistrarLoginUseCase registrarLoginUseCase;
    private final EmitirTokensUseCase emitirTokensUseCase;
    private final RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase;

    public AutenticarUsuarioUseCase (UsuarioRepository usuarioRepository,
        PasswordHasherUsuario passwordHasherUsuario,
        RegistrarLoginUseCase registrarLoginUseCase,
        RegistrarFalhaLoginUseCase registrarFalhaLoginUseCase,
        VerificarBloqueioUsuarioUseCase verificarBloqueioUsuarioUseCase,
        EmitirTokensUseCase emitirTokensUseCase, RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase) {

        this.usuarioRepository = usuarioRepository;
        this.passwordHasherUsuario = passwordHasherUsuario;
        this.verificarBloqueioUsuarioUseCase = verificarBloqueioUsuarioUseCase;
        this.registrarFalhaLoginUseCase = registrarFalhaLoginUseCase;
        this.registrarLoginUseCase = registrarLoginUseCase;
        this.emitirTokensUseCase = emitirTokensUseCase;
        this.registrarEventoAutenticacaoUseCase = registrarEventoAutenticacaoUseCase;
    }

    private void registrarEventoFalha(Long usuarioId, String ipOrigem, String userAgent){
        RegistrarEventoAutenticacaoInput eventoFalha = new RegistrarEventoAutenticacaoInput(usuarioId, null, TipoEventoAutenticacao.LOGIN_FALHA, ipOrigem, userAgent);

        registrarEventoAutenticacaoUseCase.registrarEvento(eventoFalha);
    }

    //metodo sera sem Transactional
    public AutenticarUsuarioOutput autenticarUsuario(AutenticarUsuarioInput input) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(input.email()).orElse(null);

        if (usuario == null) {
            registrarEventoFalha(null, input.ipOrigem(), input.userAgent());

            throw new CredenciaisInvalidasException("Email ou senha inválidos");
        }

        switch (usuario.getStatus()) {
            case ATIVO:
                break;

            case BLOQUEADO:
                try{

                usuario = verificarBloqueioUsuarioUseCase.verificarBloqueioPorTempo(usuario.getId());

                } catch (UsuarioBloqueadoException erro) {

                    registrarEventoFalha(usuario.getId(), input.ipOrigem(), input.userAgent());
                    throw erro;
                }
                break;

            case INATIVO:
                registrarEventoFalha(usuario.getId(), input.ipOrigem(), input.userAgent());
                throw new UsuarioInativoException("Usuário inativo");

            case PENDENTE_ATIVACAO:
                registrarEventoFalha(usuario.getId(), input.ipOrigem(), input.userAgent());
                throw new UsuarioPendenteException("Usuário ainda pendente ativação");
        }

        if (usuario.getStatus() != StatusUsuario.ATIVO) {
            
            registrarEventoFalha(usuario.getId(), input.ipOrigem(), input.userAgent());

            throw new CredenciaisInvalidasException("Email ou senha inválidos");
        }

        if(passwordHasherUsuario.matches(input.senha(), usuario.getSenhaHash())) {
            registrarLoginUseCase.registrarLogin(usuario.getId());

        } else {
            registrarFalhaLoginUseCase.registrarFalha(usuario.getId(), input.ipOrigem(), input.userAgent());
            throw new CredenciaisInvalidasException("Email ou senha inválidos");
        }

        AutenticarUsuarioOutput token = emitirTokensUseCase.emitir(
            usuario.getId(), input.ipOrigem(), input.userAgent(), usuario.getSenhaHash());
        
        return token;
    }
}
