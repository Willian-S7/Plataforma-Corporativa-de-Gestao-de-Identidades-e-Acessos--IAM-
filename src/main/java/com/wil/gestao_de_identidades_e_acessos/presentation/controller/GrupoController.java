package com.wil.gestao_de_identidades_e_acessos.presentation.controller;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AtualizarGrupoInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.CriarGrupoInput;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.AdicionarRoleGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.AtivarGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.AtualizarGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.BuscarGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.CriarGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.DesativarGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.ListarGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.RemoverRoleGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.GrupoRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.response.GrupoResponse;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.response.RoleResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/grupos")
public class GrupoController {

    private final AtivarGrupoUseCase ativarGrupoUseCase;
    private final AtualizarGrupoUseCase  atualizarGrupoUseCase;
    private final BuscarGrupoUseCase buscarGrupoUseCase;
    private final CriarGrupoUseCase criarGrupoUseCase;
    private final DesativarGrupoUseCase desativarGrupoUseCase;
    private final ListarGrupoUseCase listarGrupoUseCase;
    private final AdicionarRoleGrupoUseCase adicionarRoleGrupoUseCase;
    private final RemoverRoleGrupoUseCase removerRoleGrupoUseCase;


    public GrupoController(AtivarGrupoUseCase ativarGrupoUseCase, AtualizarGrupoUseCase atualizarGrupoUseCase, BuscarGrupoUseCase buscarGrupoUseCase, CriarGrupoUseCase criarGrupoUseCase, DesativarGrupoUseCase desativarGrupoUseCase, ListarGrupoUseCase listarGrupoUseCase, AdicionarRoleGrupoUseCase adicionarRoleGrupoUseCase, RemoverRoleGrupoUseCase removerRoleGrupoUseCase) {
        this.ativarGrupoUseCase = ativarGrupoUseCase;
        this.atualizarGrupoUseCase = atualizarGrupoUseCase;
        this.buscarGrupoUseCase = buscarGrupoUseCase;
        this.criarGrupoUseCase = criarGrupoUseCase;
        this.desativarGrupoUseCase = desativarGrupoUseCase;
        this.listarGrupoUseCase = listarGrupoUseCase;
        this.adicionarRoleGrupoUseCase = adicionarRoleGrupoUseCase;
        this.removerRoleGrupoUseCase = removerRoleGrupoUseCase;
    }

    private GrupoResponse toDTO(Grupo grupo){

        Set<RoleResponse> roles = grupo.getRoles().stream().map(role -> new RoleResponse(
            role.getId(), role.getCodigo(), role.getNome(), role.getDescricao(),
            role.isAtivo(), role.getDataCriacao(), role.getPermissoes()
        )).collect(Collectors.toSet());

        return new GrupoResponse(
            grupo.getId(),
            grupo.getNome(),
            grupo.getDescricao(),
            grupo.isAtivo(),
            grupo.getDataCriacao(),
            roles
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('GRUPO_CREATE')")
    public ResponseEntity<GrupoResponse> criarGrupo(@RequestBody @Valid GrupoRequest request) {
        CriarGrupoInput input = new CriarGrupoInput(
            request.nome(),
            request.descricao()
        );
        Grupo grupo = criarGrupoUseCase.criarGrupo(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(grupo));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('GRUPO_READ')")
    public ResponseEntity<List<GrupoResponse>> listarGrupos() {
        List<GrupoResponse> lista = listarGrupoUseCase.listarGrupos().stream().map(grupo -> toDTO(grupo)).toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('GRUPO_READ')")
    public ResponseEntity<GrupoResponse> buscarGrupo(@PathVariable Long id) {
        Grupo grupo = buscarGrupoUseCase.buscarGrupoPorId(id);
        return ResponseEntity.ok(toDTO(grupo));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('GRUPO_UPDATE')")
    public ResponseEntity<GrupoResponse> atualizarGrupo(@PathVariable Long id, @RequestBody @Valid GrupoRequest request) {
        AtualizarGrupoInput input = new AtualizarGrupoInput(
            id, request.nome(), request.descricao()
        );
        Grupo grupo = atualizarGrupoUseCase.atualizarGrupo(input);
        return ResponseEntity.ok(toDTO(grupo));
    }

    @PatchMapping("/{id}/ativar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GrupoResponse> ativarGrupo(@PathVariable Long id){
        Grupo grupo = ativarGrupoUseCase.ativarGrupo(id);
        return ResponseEntity.ok(toDTO(grupo));
    }

    @PatchMapping("/{id}/desativar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GrupoResponse> desativarGrupo(@PathVariable Long id){
        Grupo grupo = desativarGrupoUseCase.desativarGrupo(id);
        return ResponseEntity.ok(toDTO(grupo));
    }

    @PutMapping("/{grupoId}/roles/{roleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GrupoResponse> adicionarRole(@PathVariable Long grupoId, @PathVariable Long roleId) {
        Grupo grupo = adicionarRoleGrupoUseCase.adicionarRole(grupoId, roleId);
        return ResponseEntity.ok(toDTO(grupo));
    }

    @DeleteMapping("/{grupoId}/roles/{roleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GrupoResponse> removerRole(@PathVariable Long grupoId, @PathVariable Long roleId) {
        Grupo grupo = removerRoleGrupoUseCase.removerRole(grupoId, roleId);
        return ResponseEntity.ok(toDTO(grupo));
    }
}
