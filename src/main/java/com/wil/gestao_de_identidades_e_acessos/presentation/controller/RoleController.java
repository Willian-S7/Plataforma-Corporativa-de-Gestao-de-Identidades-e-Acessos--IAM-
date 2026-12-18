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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AtualizarRoleInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.CriarRoleInput;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases.AdicionarPermissaoRoleUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases.AtivarRoleUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases.AtualizarRoleUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases.BuscarRoleUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases.CriarRoleUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases.DesativarRoleUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases.ListarRoleUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.roleUseCases.RemoverPermissaoRoleUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.Permissao;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.RoleRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.response.RoleResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/roles")
public class RoleController {

    private final AtivarRoleUseCase ativarRoleUseCase;
    private final AtualizarRoleUseCase atualizarRoleUseCase;
    private final BuscarRoleUseCase buscarRoleUseCase;
    private final CriarRoleUseCase criarRoleUseCase;
    private final DesativarRoleUseCase desativarRoleUseCase;
    private final ListarRoleUseCase listarRoleUseCase;
    private final AdicionarPermissaoRoleUseCase adicionarPermissaoRoleUseCase;
    private final RemoverPermissaoRoleUseCase removerPermissaoRoleUseCase;

    public RoleController(AtivarRoleUseCase ativarRoleUseCase, AtualizarRoleUseCase atualizarRoleUseCase, BuscarRoleUseCase buscarRoleUseCase, CriarRoleUseCase criarRoleUseCase, DesativarRoleUseCase desativarRoleUseCase, ListarRoleUseCase listarRoleUseCase, AdicionarPermissaoRoleUseCase adicionarPermissaoRoleUseCase,RemoverPermissaoRoleUseCase removerPermissaoRoleUseCase) {
        this.ativarRoleUseCase = ativarRoleUseCase;
        this.atualizarRoleUseCase = atualizarRoleUseCase;
        this.buscarRoleUseCase = buscarRoleUseCase;
        this.criarRoleUseCase = criarRoleUseCase;
        this.desativarRoleUseCase = desativarRoleUseCase;
        this.listarRoleUseCase = listarRoleUseCase;
        this.adicionarPermissaoRoleUseCase = adicionarPermissaoRoleUseCase;
        this.removerPermissaoRoleUseCase = removerPermissaoRoleUseCase;
    }

    private RoleResponse toDTO(Role role) {
        RoleResponse response = new RoleResponse(
            role.getId(),
            role.getCodigo(),
            role.getNome(),
            role.getDescricao(),
            role.isAtivo(),
            role.getDataCriacao(),
            role.getPermissoes()
        );

        return response;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ROLE_CREATE')")
    public ResponseEntity<RoleResponse> criarRole(@RequestBody @Valid RoleRequest request) {
        CriarRoleInput input = new CriarRoleInput(request.codigo(), request.nome(), request.descricao());
        Role role = criarRoleUseCase.criarRole(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(role));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ROLE_READ')")
    public ResponseEntity<List<RoleResponse>> listarRoles(){
        List<RoleResponse> lista = listarRoleUseCase.listarRole().stream().map(role -> toDTO(role)).toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ROLE_READ')")
    public ResponseEntity<RoleResponse> buscarRole(@PathVariable Long id) {
        Role role = buscarRoleUseCase.buscarRole(id);
        return ResponseEntity.ok(toDTO(role));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ROLE_UPDATE')")
    public ResponseEntity<RoleResponse> atualizarRole(@PathVariable Long id, @RequestBody @Valid RoleRequest request) {
        AtualizarRoleInput input = new AtualizarRoleInput(id, request.codigo(), request.nome(), request.descricao());
        Role role = atualizarRoleUseCase.atualizarRole(input);
        return ResponseEntity.ok(toDTO(role));
    }

    @PatchMapping("/{id}/ativar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoleResponse> ativarRole(@PathVariable Long id) {
        Role role = ativarRoleUseCase.ativarRole(id);
        return ResponseEntity.ok(toDTO(role));
    }

    @PatchMapping("/{id}/desativar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoleResponse> desativarRole(@PathVariable Long id) {
        Role role = desativarRoleUseCase.desativarRole(id);
        return ResponseEntity.ok(toDTO(role));
    }

    @PutMapping("/{id}/permissoes/{permissao}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoleResponse> adicionarPermissao(@PathVariable Long id, @PathVariable Permissao permissao) {
        Role role = adicionarPermissaoRoleUseCase.adicionarPermissao(id, permissao);
        return ResponseEntity.ok(toDTO(role));
    }

    @DeleteMapping("/{id}/permissoes/{permissao}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoleResponse> removerPermissao(@PathVariable Long id, @PathVariable Permissao permissao) {
        Role role = removerPermissaoRoleUseCase.removerPermissao(id, permissao);
        return ResponseEntity.ok(toDTO(role));
    }
}
