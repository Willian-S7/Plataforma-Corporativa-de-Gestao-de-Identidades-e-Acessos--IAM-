package com.wil.gestao_de_identidades_e_acessos.application.usecase.departamentoUseCases;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.CriarDepartamentoInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarAuditoriaInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.DepartamentoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.auditoriaUseCases.RegistrarAuditoriaUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.AcaoAuditoria;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.RecursoAuditoria;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.departamentoException.DepartamentoJaExistenteException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Departamento;

import jakarta.transaction.Transactional;

@Service 
public class CriarDepartamentoUseCase {

    private final DepartamentoRepository departamentoRepository;
    private final RegistrarAuditoriaUseCase registrarAuditoriaUseCase;

    public CriarDepartamentoUseCase(DepartamentoRepository departamentoRepository,
        RegistrarAuditoriaUseCase registrarAuditoriaUseCase) {
        this.departamentoRepository = departamentoRepository;
        this.registrarAuditoriaUseCase = registrarAuditoriaUseCase;
    }

    @Transactional 
    public Departamento criarDepartamento(CriarDepartamentoInput input) {
        Departamento departamento = new Departamento();

        if(departamentoRepository.existsByNomeIgnoreCase(input.nome())) {
            throw new DepartamentoJaExistenteException("Departamento já cadastrado");
        }

        departamento.setNome(input.nome());
        departamento.setDescricao(input.descricao());
        departamento.setDataCriacao(Instant.now());
        departamento.setAtivo(true);

        Departamento salvo = departamentoRepository.save(departamento);

        Map<String, Object> dadosNovos = new HashMap<>();

        dadosNovos.put("nome", salvo.getNome());
        dadosNovos.put("descricao", salvo.getDescricao());
        dadosNovos.put("ativo", salvo.isAtivo());

        RegistrarAuditoriaInput auditoria = new RegistrarAuditoriaInput(
            RecursoAuditoria.DEPARTAMENTO,
            salvo.getId().toString(),
            AcaoAuditoria.CRIAR,
            null,
            dadosNovos);

        registrarAuditoriaUseCase.registrarAuditoria(auditoria);

        return salvo;
    }

}
