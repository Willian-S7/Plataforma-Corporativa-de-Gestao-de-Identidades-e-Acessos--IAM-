package com.wil.gestao_de_identidades_e_acessos.presentation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.AtivarGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.AtualizarGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.BuscarGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.CriarGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.DesativarGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases.ListarGrupoUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.GrupoRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.response.GrupoResponse;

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
    public GrupoController(AtivarGrupoUseCase ativarGrupoUseCase, AtualizarGrupoUseCase atualizarGrupoUseCase, BuscarGrupoUseCase buscarGrupoUseCase, CriarGrupoUseCase criarGrupoUseCase, DesativarGrupoUseCase desativarGrupoUseCase, ListarGrupoUseCase listarGrupoUseCase) {
        this.ativarGrupoUseCase = ativarGrupoUseCase;
        this.atualizarGrupoUseCase = atualizarGrupoUseCase;
        this.buscarGrupoUseCase = buscarGrupoUseCase;
        this.criarGrupoUseCase = criarGrupoUseCase;
        this.desativarGrupoUseCase = desativarGrupoUseCase;
        this.listarGrupoUseCase = listarGrupoUseCase;
    }

    private GrupoResponse toDTO(Grupo grupo){
        return new GrupoResponse(
            grupo.getId(),
            grupo.getNome(),
            grupo.getDescricao(),
            grupo.isAtivo(),
            grupo.getDataCriacao()
        );
    }

    @PostMapping
    public ResponseEntity<GrupoResponse> criarGrupo(@RequestBody @Valid GrupoRequest request) {
        CriarGrupoInput input = new CriarGrupoInput(
            request.nome(),
            request.descricao()
        );
        Grupo grupo = criarGrupoUseCase.criarGrupo(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(grupo));
    }

    @GetMapping
    public ResponseEntity<List<GrupoResponse>> listarGrupos() {
        List<GrupoResponse> lista = listarGrupoUseCase.listarGrupos().stream().map(grupo -> toDTO(grupo)).toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GrupoResponse> buscarGrupo(@PathVariable Long id) {
        Grupo grupo = buscarGrupoUseCase.buscarGrupoPorId(id);
        return ResponseEntity.ok(toDTO(grupo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GrupoResponse> atualizarGrupo(@PathVariable Long id, @RequestBody @Valid GrupoRequest request) {
        AtualizarGrupoInput input = new AtualizarGrupoInput(
            id, request.nome(), request.descricao()
        );
        Grupo grupo = atualizarGrupoUseCase.atualizarGrupo(input);
        return ResponseEntity.ok(toDTO(grupo));
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<GrupoResponse> ativarGrupo(@PathVariable Long id){
        Grupo grupo = ativarGrupoUseCase.ativarGrupo(id);
        return ResponseEntity.ok(toDTO(grupo));
    }

    @PatchMapping("/{id}/desativar")
    public ResponseEntity<GrupoResponse> desativarGrupo(@PathVariable Long id){
        Grupo grupo = desativarGrupoUseCase.desativarGrupo(id);
        return ResponseEntity.ok(toDTO(grupo));
    }
}
