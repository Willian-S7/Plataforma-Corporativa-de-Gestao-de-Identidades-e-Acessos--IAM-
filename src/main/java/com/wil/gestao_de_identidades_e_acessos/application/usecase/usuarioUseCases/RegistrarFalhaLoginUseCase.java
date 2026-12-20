package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarEventoAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.SessaoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.application.service.ControleTentativasService;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioNotFoundException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

@Service
public class RegistrarFalhaLoginUseCase {

    private final UsuarioRepository usuarioRepository;
    private final ControleTentativasService controleTentativasService;
    private final SessaoAutenticacaoRepository sessaoAutenticacaoRepository;
    private final RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase;

    public RegistrarFalhaLoginUseCase(UsuarioRepository usuarioRepository, ControleTentativasService controleTentativasService, SessaoAutenticacaoRepository  sessaoAutenticacaoRepository, RegistrarEventoAutenticacaoUseCase registrarEventoAutenticacaoUseCase) {
        this.usuarioRepository = usuarioRepository;
        this.controleTentativasService = controleTentativasService;
        this.sessaoAutenticacaoRepository = sessaoAutenticacaoRepository;
        this.registrarEventoAutenticacaoUseCase = registrarEventoAutenticacaoUseCase;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarFalha(Long usuarioId, String ipOrigem, String userAgent) {
        
        Usuario usuario = usuarioRepository.findByIdForUpdate(usuarioId)
        .orElseThrow(() -> new UsuarioNotFoundException("Usuario não encontrado"));
        Instant agora = Instant.now();
        
        boolean bloqueado = controleTentativasService.registrarFalha(usuario, agora);

        RegistrarEventoAutenticacaoInput inputEvento = new RegistrarEventoAutenticacaoInput(usuarioId, null, TipoEventoAutenticacao.LOGIN_FALHA, ipOrigem, userAgent);

        registrarEventoAutenticacaoUseCase.registrarEvento(inputEvento);

        if(bloqueado) {
            RegistrarEventoAutenticacaoInput inputEventoBloqueado = new RegistrarEventoAutenticacaoInput(usuarioId, null, TipoEventoAutenticacao.USUARIO_BLOQUEADO, ipOrigem, userAgent);

            registrarEventoAutenticacaoUseCase.registrarEvento(inputEventoBloqueado);
            
            sessaoAutenticacaoRepository.revogarSessoesAtivasPorUsuario(usuarioId, agora);
        }
        
        usuarioRepository.save(usuario);
    }


}
