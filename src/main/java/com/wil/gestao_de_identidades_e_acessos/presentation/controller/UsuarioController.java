package com.wil.gestao_de_identidades_e_acessos.presentation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AtualizarUsuarioInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.CriarUsuarioInput;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.AdicionarGrupoUsuarioUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.AtivarUsuarioUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.AtualizarUsuarioUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.BuscarUsuarioUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.CriarUsuarioUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.DesativarUsuarioUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.DesbloquearUsuarioUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.ListarUsuarioUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.RemoverGrupoUsuarioUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.AtualizarUsuarioRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.UsuarioRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.response.UsuarioResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final AtivarUsuarioUseCase ativarUsuarioUseCase;
    private final AtualizarUsuarioUseCase atualizarUsuarioUseCase;
    private final BuscarUsuarioUseCase buscarUsuarioUseCase;
    private final CriarUsuarioUseCase criarUsuarioUseCase;
    private final DesativarUsuarioUseCase desativarUsuarioUseCase;
    private final DesbloquearUsuarioUseCase desbloquearUsuarioUseCase;
    private final ListarUsuarioUseCase listarUsuarioUseCase;
    private final AdicionarGrupoUsuarioUseCase adicionarGrupoUsuarioUseCase;
    private final RemoverGrupoUsuarioUseCase removerGrupoUsuarioUseCase;

    public UsuarioController(
        AtivarUsuarioUseCase ativarUsuarioUseCase,
        AtualizarUsuarioUseCase atualizarUsuarioUseCase,
        BuscarUsuarioUseCase buscarUsuarioUseCase,
        CriarUsuarioUseCase criarUsuarioUseCase,
        DesativarUsuarioUseCase desativarUsuarioUseCase,
        DesbloquearUsuarioUseCase desbloquearUsuarioUseCase,
        ListarUsuarioUseCase listarUsuarioUseCase,
        AdicionarGrupoUsuarioUseCase adicionarGrupoUsuarioUseCase,
        RemoverGrupoUsuarioUseCase removerGrupoUsuarioUseCase
    ){
        this.ativarUsuarioUseCase = ativarUsuarioUseCase;
        this.atualizarUsuarioUseCase = atualizarUsuarioUseCase;
        this.buscarUsuarioUseCase = buscarUsuarioUseCase;
        this.criarUsuarioUseCase = criarUsuarioUseCase;
        this.desativarUsuarioUseCase = desativarUsuarioUseCase;
        this.desbloquearUsuarioUseCase = desbloquearUsuarioUseCase;
        this.listarUsuarioUseCase = listarUsuarioUseCase;
        this.adicionarGrupoUsuarioUseCase = adicionarGrupoUsuarioUseCase;
        this.removerGrupoUsuarioUseCase = removerGrupoUsuarioUseCase;
    }

    private UsuarioResponse toDTO(Usuario usuario) {
        return new UsuarioResponse(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getStatus(),
            usuario.getDataCriacao(),
            usuario.getDataAtualizacao(),
            usuario.getDepartamentoId()
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USUARIO_CREATE')")
    public ResponseEntity<UsuarioResponse> criarUsuario(@RequestHeader("Idempotency-Key") String idempotencyKey,
        @RequestBody @Valid UsuarioRequest request) {
        CriarUsuarioInput input = new CriarUsuarioInput(
            request.nome(),
            request.email(),
            request.senha(),
            request.departamentoId()
        );

        Usuario  usuario = criarUsuarioUseCase.criarUsuario(input, idempotencyKey);

        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(usuario));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USUARIO_UPDATE')")
    public ResponseEntity<UsuarioResponse> atualizarUsuario(@PathVariable Long id, @RequestBody @Valid AtualizarUsuarioRequest request) {
        AtualizarUsuarioInput input = new AtualizarUsuarioInput(
            request.nome(),
            request.email(),
            request.departamentoId()
        );

        Usuario usuario = atualizarUsuarioUseCase.atualizarUsuario(id, input);
        return ResponseEntity.ok(toDTO(usuario));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USUARIO_READ')")
    public ResponseEntity<List<UsuarioResponse>> listarUsuarios() {
        return ResponseEntity.ok(listarUsuarioUseCase.listarUsuarios().stream().map(usuario -> toDTO(usuario)).toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USUARIO_READ')")
    public ResponseEntity<UsuarioResponse> buscarUsuario(@PathVariable Long id) {
        Usuario usuario = buscarUsuarioUseCase.buscarUsuario(id);
        return ResponseEntity.ok(toDTO(usuario));
    }

    @PatchMapping("/{id}/ativar")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USUARIO_ATIVAR')")
    public ResponseEntity<UsuarioResponse> ativarUsuario(@PathVariable Long id) {
        Usuario usuario = ativarUsuarioUseCase.ativarUsuario(id);
        return ResponseEntity.ok(toDTO(usuario));
    }

    @PatchMapping("/{id}/desativar")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USUARIO_DESATIVAR')")
    public ResponseEntity<UsuarioResponse> desativarUsuario(@PathVariable Long id) {
        Usuario usuario = desativarUsuarioUseCase.desativarUsuario(id);
        return ResponseEntity.ok(toDTO(usuario));
    }

    @PatchMapping("/{id}/desbloquear")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USUARIO_DESBLOQUEAR')")
    public ResponseEntity<UsuarioResponse> desbloquearUsuario(@PathVariable Long id){
        Usuario usuario = desbloquearUsuarioUseCase.desbloquearUsuario(id);
        return ResponseEntity.ok(toDTO(usuario));
    }

    @PutMapping("/{usuarioId}/grupos/{grupoId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> adicionarGrupo(@PathVariable Long usuarioId, @PathVariable Long grupoId) {
        adicionarGrupoUsuarioUseCase.adicionarGrupo(usuarioId, grupoId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{usuarioId}/grupos/{grupoId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> removerGrupo(@PathVariable Long usuarioId, @PathVariable Long grupoId) {
        removerGrupoUsuarioUseCase.removerGrupo(usuarioId, grupoId);
        return ResponseEntity.noContent().build();
    }
}
