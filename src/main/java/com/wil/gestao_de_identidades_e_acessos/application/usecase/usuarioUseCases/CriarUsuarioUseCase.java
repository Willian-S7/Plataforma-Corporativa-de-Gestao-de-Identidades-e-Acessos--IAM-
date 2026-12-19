package com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.CriarUsuarioInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.IdempotencyRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.PasswordHasherUsuario;
import com.wil.gestao_de_identidades_e_acessos.application.port.RequestFingerprintGenerator;
import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.application.service.PoliticaSenhaService;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.departamentoUseCases.BuscarDepartamentoUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.departamentoException.DepartamentoInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.IdempotencyKeyReutilizadaException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioEmailJaExisteException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Departamento;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Idempotency;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;
import org.springframework.transaction.annotation.Transactional;

@Service 
public class CriarUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;
    private final PasswordHasherUsuario passwordHasherUsuario;
    private final BuscarDepartamentoUseCase buscarDepartamentoUseCase;
    private final IdempotencyRepository idempotencyRepository;
    private final RequestFingerprintGenerator requestFingerprintGenerator;
    private final PoliticaSenhaService politicaSenhaService;

    public CriarUsuarioUseCase(UsuarioRepository usuarioRepository, PasswordHasherUsuario passwordHasherUsuario, BuscarDepartamentoUseCase buscarDepartamentoUseCase, IdempotencyRepository idempotencyRepository, RequestFingerprintGenerator requestFingerprintGenerator, PoliticaSenhaService politicaSenhaService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordHasherUsuario = passwordHasherUsuario;
        this.buscarDepartamentoUseCase = buscarDepartamentoUseCase;
        this.idempotencyRepository = idempotencyRepository;
        this.requestFingerprintGenerator = requestFingerprintGenerator;
        this.politicaSenhaService = politicaSenhaService;
    }

    @Transactional
    public Usuario criarUsuario(CriarUsuarioInput input, String idempotencyKey){

        String fingerprint = requestFingerprintGenerator.gerar(input);

        boolean newKey = idempotencyRepository.registrarSeNaoExistir(idempotencyKey, fingerprint);
        
        if (!newKey) {
            Idempotency exists = idempotencyRepository.buscarPorChave(idempotencyKey)
            .orElseThrow(() -> new IllegalStateException("Chave de idempotência não encontrada."));

                if(!exists.getFingerPrint().equals(fingerprint)) {
                    throw new IdempotencyKeyReutilizadaException("A chave de idempotência já foi utilizada em outra requisição com dados diferentes");
                }

                if(exists.getUsuarioId() == null) {
                    throw new IllegalStateException("A chave não possui um resultado registrado");
                }

                return usuarioRepository.findById(exists.getUsuarioId()).orElseThrow(() -> new IllegalStateException("Usuário associado à idempotência não encontrado."));
        }

        politicaSenhaService.validarSenha(input.senha());

        if (usuarioRepository.existsByEmailIgnoreCase(input.email())) {
            throw new UsuarioEmailJaExisteException("Email já cadastrado");
        }

        Usuario usuario = new Usuario();
        Departamento departamento = buscarDepartamentoUseCase.buscarDepartamentoById(input.departamentoId());

        if (!departamento.isAtivo()) {
            throw new DepartamentoInativoException("Departamento está desativado");
        }

        String passHash = passwordHasherUsuario.hash(input.senha());

        Instant agora = Instant.now();

        usuario.setNome(input.nome());
        usuario.setEmail(input.email());
        usuario.setStatus(StatusUsuario.PENDENTE_ATIVACAO);
        usuario.setSenhaHash(passHash);
        usuario.setTentativasFalhas(0);
        usuario.setBloqueadoAte(null);
        usuario.setDataCriacao(agora);
        usuario.setDataAtualizacao(agora);
        usuario.setDepartamentoId(input.departamentoId());

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        idempotencyRepository.concluir(idempotencyKey, usuarioSalvo.getId());

        return usuarioSalvo;
    }
}
