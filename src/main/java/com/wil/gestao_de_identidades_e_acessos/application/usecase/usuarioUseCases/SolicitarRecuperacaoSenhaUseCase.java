package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarEventoAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.event.RecuperacaoSenhaSolicitadaEvent;
import com.wil.gestao_de_identidades_e_acessos.application.port.OpaqueTokenGenerator;
import com.wil.gestao_de_identidades_e_acessos.application.port.OpaqueTokenHasher;
import com.wil.gestao_de_identidades_e_acessos.application.port.TokenRecuperacaoSenhaRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.domain.model.TokenRecuperacaoSenha;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

import jakarta.transaction.Transactional;

@Service
public class SolicitarRecuperacaoSenhaUseCase {

    private final OpaqueTokenGenerator opaqueTokenGenerator;
    private final OpaqueTokenHasher opaqueTokenHasher;
    private final UsuarioRepository usuarioRepository;
    private final TokenRecuperacaoSenhaRepository tokenRecuperacaoSenhaRepository;
    private final Duration duracaoTokenRecuperacao;
    private final ApplicationEventPublisher eventPublisher;
    private final RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase;

    public SolicitarRecuperacaoSenhaUseCase(OpaqueTokenGenerator opaqueTokenGenerator,
            OpaqueTokenHasher opaqueTokenHasher, UsuarioRepository usuarioRepository,
            TokenRecuperacaoSenhaRepository tokenRecuperacaoSenhaRepository, @Value ("${iam.recuperacao-senha.ttl:15m}") Duration duracaoTokenRecuperacao, ApplicationEventPublisher eventPublisher, RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase) {
        this.opaqueTokenGenerator = opaqueTokenGenerator;
        this.opaqueTokenHasher = opaqueTokenHasher;
        this.usuarioRepository = usuarioRepository;
        this.tokenRecuperacaoSenhaRepository = tokenRecuperacaoSenhaRepository;
        this.duracaoTokenRecuperacao = duracaoTokenRecuperacao;
        this.eventPublisher = eventPublisher;
        this.registrarEventoAutenticacaoUseCase = registrarEventoAutenticacaoUseCase;
    }

    @Transactional
    public void solicitarRecuperacao(String email, String ipOrigem, String userAgent) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email).orElse(null);

        if (usuario == null) {
            return;
        }

        Usuario usuarioUpdate = usuarioRepository.findByIdForUpdate(usuario.getId()).orElse(null);

        if (usuarioUpdate == null || usuarioUpdate.getStatus() != StatusUsuario.ATIVO) {
            return;
        }

        if (!usuarioUpdate.getEmail().equalsIgnoreCase(email)) {
            return;
        }

        Instant agora = Instant.now();

        tokenRecuperacaoSenhaRepository.revogarTokensAtivosPorUsuario(usuarioUpdate.getId(), agora);

        UUID id = UUID.randomUUID();

        String tokenOriginal = opaqueTokenGenerator.gerar();

        String tokenHash = opaqueTokenHasher.gerarHash(tokenOriginal);

        Instant tokenExpiracao = agora.plus(duracaoTokenRecuperacao);

        TokenRecuperacaoSenha token = new TokenRecuperacaoSenha(id, usuarioUpdate.getId(), tokenHash, agora, tokenExpiracao, null, null);

        tokenRecuperacaoSenhaRepository.save(token);

        RegistrarEventoAutenticacaoInput evento = new RegistrarEventoAutenticacaoInput(
            usuario.getId(), null, TipoEventoAutenticacao.RECUPERACAO_SENHA_SOLICITADA, ipOrigem, userAgent);

        registrarEventoAutenticacaoUseCase.registrarEvento(evento);

        eventPublisher.publishEvent(new RecuperacaoSenhaSolicitadaEvent(usuarioUpdate.getEmail(), tokenOriginal, tokenExpiracao));
    }
}
