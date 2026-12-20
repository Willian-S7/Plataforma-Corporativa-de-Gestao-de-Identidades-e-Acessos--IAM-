package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RedefinirSenhaInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarEventoAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.OpaqueTokenHasher;
import com.wil.gestao_de_identidades_e_acessos.application.port.PasswordHasherUsuario;
import com.wil.gestao_de_identidades_e_acessos.application.port.SessaoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.TokenRecuperacaoSenhaRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.application.service.PoliticaSenhaService;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.NovaSenhaIgualAnteriorException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.TokenRecuperacaoSenhaInvalidoException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.TokenRecuperacaoSenha;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

import java.time.Instant;

import jakarta.transaction.Transactional;

@Service
public class RedefinirSenhaUseCase {

    private final OpaqueTokenHasher opaqueTokenHasher;
    private final TokenRecuperacaoSenhaRepository tokenRecuperacaoSenhaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordHasherUsuario passwordHasherUsuario;
    private final PoliticaSenhaService politicaSenhaService;
    private final SessaoAutenticacaoRepository sessaoAutenticacaoRepository;
    private final RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase;

    public RedefinirSenhaUseCase(OpaqueTokenHasher opaqueTokenHasher,
            TokenRecuperacaoSenhaRepository tokenRecuperacaoSenhaRepository, UsuarioRepository usuarioRepository,
            PasswordHasherUsuario passwordHasherUsuario, PoliticaSenhaService politicaSenhaService,
            SessaoAutenticacaoRepository sessaoAutenticacaoRepository, RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase) {
        this.opaqueTokenHasher = opaqueTokenHasher;
        this.tokenRecuperacaoSenhaRepository = tokenRecuperacaoSenhaRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordHasherUsuario = passwordHasherUsuario;
        this.politicaSenhaService = politicaSenhaService;
        this.sessaoAutenticacaoRepository = sessaoAutenticacaoRepository;
        this.registrarEventoAutenticacaoUseCase = registrarEventoAutenticacaoUseCase;
    }

    @Transactional
    public void redefinirSenha(RedefinirSenhaInput input, String ipOrigem, String userAgent) {

        politicaSenhaService.validarSenha(input.novaSenha());

        String tokenHash = opaqueTokenHasher.gerarHash(input.token());

        Long usuarioId = tokenRecuperacaoSenhaRepository.buscarUsuarioIdPorTokenHash(tokenHash).orElseThrow(() -> new TokenRecuperacaoSenhaInvalidoException("Token inválido ou expirado"));

        Usuario usuario = usuarioRepository.findByIdForUpdate(usuarioId).orElseThrow(() -> new TokenRecuperacaoSenhaInvalidoException( "Token inválido ou expirado"));

        TokenRecuperacaoSenha token = tokenRecuperacaoSenhaRepository.findByTokenHashForUpdate(tokenHash).orElseThrow(() -> new TokenRecuperacaoSenhaInvalidoException( "Token inválido ou expirado"));

        if(!token.getUsuarioId().equals(usuario.getId())) {
            throw new TokenRecuperacaoSenhaInvalidoException("Token inválido ou expirado");
        }

        if(!token.estaValido(Instant.now())){
            throw new TokenRecuperacaoSenhaInvalidoException("Token inválido ou expirado");
        }

        if(usuario.getStatus() != StatusUsuario.ATIVO) {
            throw new TokenRecuperacaoSenhaInvalidoException("Token inválido ou expirado");
        }

        if(passwordHasherUsuario.matches(input.novaSenha(), usuario.getSenhaHash())){
           throw new NovaSenhaIgualAnteriorException("Nova senha igual a anterior"); 
        }

        String novaSenhaHash = passwordHasherUsuario.hash(input.novaSenha());
        Instant agora = Instant.now();

        usuario.setSenhaHash(novaSenhaHash);
        usuario.setDataAtualizacao(agora);
        usuario.setTentativasFalhas(0);

        token.registrarUso(agora);

        usuarioRepository.save(usuario);

        tokenRecuperacaoSenhaRepository.save(token);

        sessaoAutenticacaoRepository.revogarSessoesAtivasPorUsuario(usuarioId, agora);

        tokenRecuperacaoSenhaRepository.revogarTokensAtivosPorUsuario(usuarioId, agora);

        RegistrarEventoAutenticacaoInput evento = new RegistrarEventoAutenticacaoInput(
            usuario.getId(), null, TipoEventoAutenticacao.SENHA_REDEFINIDA, ipOrigem, userAgent);

        registrarEventoAutenticacaoUseCase.registrarEvento(evento);
    }
}
