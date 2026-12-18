package com.wil.gestao_de_identidades_e_acessos.presentation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AtualizarDepartamentoInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.CriarDepartamentoInput;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.departamentoUseCases.AtivarDepartamentoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.departamentoUseCases.AtualizarDepartamentoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.departamentoUseCases.BuscarDepartamentoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.departamentoUseCases.CriarDepartamentoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.departamentoUseCases.DesativarDepartamentoUseCase;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.departamentoUseCases.ListarDepartamentosUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Departamento;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.DepartamentoRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.response.DepartamentoResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping ("/departamentos")
public class DepartamentoController {

    private final CriarDepartamentoUseCase criarDepartamentoUseCase;
    private final BuscarDepartamentoUseCase buscarDepartamentoUseCase;
    private final ListarDepartamentosUseCase listarDepartamentosUseCase;
    private final AtualizarDepartamentoUseCase atualizarDepartamentoUseCase;
    private final DesativarDepartamentoUseCase desativarDepartamentoUseCase;
    private final AtivarDepartamentoUseCase ativarDepartamentoUseCase;

    public DepartamentoController(
        CriarDepartamentoUseCase criarDepartamentoUseCase,
        BuscarDepartamentoUseCase buscarDepartamentoUseCase,
        ListarDepartamentosUseCase listarDepartamentosUseCase,
        AtualizarDepartamentoUseCase atualizarDepartamentoUseCase,
        DesativarDepartamentoUseCase desativarDepartamentoUseCase,
        AtivarDepartamentoUseCase ativarDepartamentoUseCase
    ) {
        this.criarDepartamentoUseCase = criarDepartamentoUseCase;
        this.buscarDepartamentoUseCase = buscarDepartamentoUseCase;
        this.listarDepartamentosUseCase = listarDepartamentosUseCase;
        this.atualizarDepartamentoUseCase = atualizarDepartamentoUseCase;
        this.desativarDepartamentoUseCase = desativarDepartamentoUseCase;
        this.ativarDepartamentoUseCase = ativarDepartamentoUseCase;
    }

    private DepartamentoResponse toDTO(Departamento departamento) {
        return new DepartamentoResponse(
            departamento.getId(),
            departamento.getNome(),
            departamento.getDescricao(),
            departamento.isAtivo(),
            departamento.getDataCriacao()
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('DEPARTAMENTO_CREATE')")
    public ResponseEntity<DepartamentoResponse> criarDepartamento(@RequestBody @Valid DepartamentoRequest request) {
        CriarDepartamentoInput input = new CriarDepartamentoInput(
            request.nome(),
            request.descricao()
        );

        Departamento departamento = criarDepartamentoUseCase.criarDepartamento(input);

        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(departamento));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('DEPARTAMENTO_READ')")
    public ResponseEntity<List<DepartamentoResponse>> listarDepartamentos(){
      List<Departamento> departamentos = listarDepartamentosUseCase.listarDepartamentos();
      
      List<DepartamentoResponse> response = departamentos.stream().map(departamento -> toDTO(departamento)).toList();

      return ResponseEntity.ok(response);
    }

    @GetMapping ("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('DEPARTAMENTO_READ')")
    public ResponseEntity<DepartamentoResponse> buscarDepartamento(@PathVariable Long id) {
        Departamento departamento = buscarDepartamentoUseCase.buscarDepartamentoById(id);

        return ResponseEntity.ok(toDTO(departamento));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('DEPARTAMENTO_UPDATE')")
    public ResponseEntity<DepartamentoResponse> atualizarDepartamento(@PathVariable Long id, @RequestBody @Valid DepartamentoRequest request) {
        AtualizarDepartamentoInput input = new AtualizarDepartamentoInput(
            request.nome(),
            request.descricao()
        );

        Departamento departamento = atualizarDepartamentoUseCase.atualizarDepartamento(id, input);

        return ResponseEntity.ok(toDTO(departamento));
    }

    @PatchMapping ("/{id}/desativar")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('DEPARTAMENTO_UPDATE')")
    public ResponseEntity<DepartamentoResponse> desativarDepartamento(@PathVariable Long id) {
        Departamento departamento = desativarDepartamentoUseCase.desativarDepartamento(id);
        return ResponseEntity.ok(toDTO(departamento));
    }

    @PatchMapping ("/{id}/ativar")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('DEPARTAMENTO_UPDATE')")
    public ResponseEntity<DepartamentoResponse> ativarDepartamento(@PathVariable Long id) {
        Departamento departamento = ativarDepartamentoUseCase.ativarDepartamento(id);
        return ResponseEntity.ok(toDTO(departamento));
    }
}
