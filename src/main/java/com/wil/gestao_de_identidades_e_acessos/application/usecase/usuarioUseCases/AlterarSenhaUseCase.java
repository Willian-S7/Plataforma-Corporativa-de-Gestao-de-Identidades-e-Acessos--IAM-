package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AlterarSenhaInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarEventoAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.PasswordHasherUsuario;
import com.wil.gestao_de_identidades_e_acessos.application.port.SessaoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.TokenRecuperacaoSenhaRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.application.service.ControleTentativasService;
import com.wil.gestao_de_identidades_e_acessos.application.service.PoliticaSenhaService;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.SenhaAtualIncorretaException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioNotFoundException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.NovaSenhaIgualAnteriorException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

import jakarta.transaction.Transactional;

@Service
public class AlterarSenhaUseCase {

    private final PasswordHasherUsuario passwordHasherUsuario;
    private final UsuarioRepository usuarioRepository;
    private final SessaoAutenticacaoRepository sessaoAutenticacaoRepository;
    private final ControleTentativasService controleTentativasService;
    private final PoliticaSenhaService politicaSenhaService;
    private final TokenRecuperacaoSenhaRepository tokenRecuperacaoSenhaRepository;
    private final RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase;

    public AlterarSenhaUseCase(PasswordHasherUsuario passwordHasherUsuario,
        UsuarioRepository usuarioRepository, 
        SessaoAutenticacaoRepository sessaoAutenticacaoRepository,
        ControleTentativasService controleTentativasService, 
        PoliticaSenhaService politicaSenhaService, 
        TokenRecuperacaoSenhaRepository tokenRecuperacaoSenhaRepository,
        RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase) {
        this.passwordHasherUsuario = passwordHasherUsuario;
        this.usuarioRepository = usuarioRepository;
        this.sessaoAutenticacaoRepository = sessaoAutenticacaoRepository;
        this.controleTentativasService = controleTentativasService;
        this.politicaSenhaService = politicaSenhaService;
        this.tokenRecuperacaoSenhaRepository = tokenRecuperacaoSenhaRepository;
        this.registrarEventoAutenticacaoUseCase = registrarEventoAutenticacaoUseCase;
    }

    @Transactional(dontRollbackOn = SenhaAtualIncorretaException.class)
    public void alterarSenha(AlterarSenhaInput input) {

        politicaSenhaService.validarSenha(input.novaSenha());

        Usuario usuario = usuarioRepository.findByIdForUpdate(input.usuarioId()).orElseThrow(() -> new UsuarioNotFoundException("Usuário não encontrado"));

        if(usuario.getStatus() != StatusUsuario.ATIVO) {
            throw new UsuarioInativoException("Usuário não ativo");
        }

        Instant agora = Instant.now();

        if (!passwordHasherUsuario.matches(input.senhaAtual(), usuario.getSenhaHash())) {
            

            boolean bloqueado = controleTentativasService.registrarFalha(usuario, agora);

            if(bloqueado) {
                sessaoAutenticacaoRepository.revogarSessoesAtivasPorUsuario(usuario.getId(), agora);

                RegistrarEventoAutenticacaoInput evento = new RegistrarEventoAutenticacaoInput(
                usuario.getId(), input.sessaoId(), TipoEventoAutenticacao.USUARIO_BLOQUEADO, input.ipOrigem(), input.userAgent()
                );

                registrarEventoAutenticacaoUseCase.registrarEvento(evento);
            }

            usuarioRepository.save(usuario);
            throw new SenhaAtualIncorretaException("Senha inválida");
        }

        if (passwordHasherUsuario.matches(input.novaSenha(), usuario.getSenhaHash())){
            throw new NovaSenhaIgualAnteriorException("Senha não pode ser igual a antiga");
        }

        String senhaNovaHash = passwordHasherUsuario.hash(input.novaSenha());
        
        usuario.setSenhaHash(senhaNovaHash);
        usuario.setDataAtualizacao(agora);
        usuario.setTentativasFalhas(0);
        
        usuarioRepository.save(usuario);

        sessaoAutenticacaoRepository.revogarSessoesAtivasPorUsuario(usuario.getId(), agora);

        tokenRecuperacaoSenhaRepository.revogarTokensAtivosPorUsuario(usuario.getId(), agora);

        RegistrarEventoAutenticacaoInput evento = new RegistrarEventoAutenticacaoInput(
            usuario.getId(), input.sessaoId(), TipoEventoAutenticacao.SENHA_ALTERADA, input.ipOrigem(), input.userAgent()
        );

        registrarEventoAutenticacaoUseCase.registrarEvento(evento);
    }
}
