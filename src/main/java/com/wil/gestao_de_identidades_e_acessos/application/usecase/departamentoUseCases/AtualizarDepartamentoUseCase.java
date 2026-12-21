package com.wil.gestao_de_identidades_e_acessos.application.usecase.departamentoUseCases;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AtualizarDepartamentoInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarAuditoriaInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.DepartamentoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.service.DadosAuditoriaMapper;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.auditoriaUseCases.RegistrarAuditoriaUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.AcaoAuditoria;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.RecursoAuditoria;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.departamentoException.DepartamentoInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.departamentoException.DepartamentoJaExistenteException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Departamento;

import jakarta.transaction.Transactional;

@Service 
public class AtualizarDepartamentoUseCase {

    private final DepartamentoRepository departamentoRepository;
    private final BuscarDepartamentoUseCase buscarDepartamentoUseCase;
    private final RegistrarAuditoriaUseCase registrarAuditoriaUseCase;
    private final DadosAuditoriaMapper dadosAuditoriaMapper;

    public AtualizarDepartamentoUseCase(DepartamentoRepository departamentoRepository, BuscarDepartamentoUseCase buscarDepartamentoUseCase, RegistrarAuditoriaUseCase registrarAuditoriaUseCase, DadosAuditoriaMapper dadosAuditoriaMapper) {
        this.departamentoRepository = departamentoRepository;
        this.buscarDepartamentoUseCase = buscarDepartamentoUseCase;
        this.registrarAuditoriaUseCase = registrarAuditoriaUseCase;
        this.dadosAuditoriaMapper = dadosAuditoriaMapper;
    }

    @Transactional
    public Departamento atualizarDepartamento(Long id, AtualizarDepartamentoInput input) {
        Departamento departamento = buscarDepartamentoUseCase.buscarDepartamentoById(id);

        if(!departamento.isAtivo()) {
            throw new DepartamentoInativoException("Departamento inativo não pode ser alterado");
        }

        if(departamentoRepository.existsByNomeIgnoreCaseAndIdNot(input.nome(), id)) {
            throw new DepartamentoJaExistenteException("Departamento já cadastrado");
        }

        Map<String, Object> dadosAnteriores = dadosAuditoriaMapper.deDepartamento(departamento);

        departamento.setNome(input.nome());
        departamento.setDescricao(input.descricao());

        Departamento salvo = departamentoRepository.save(departamento);

        Map<String, Object> dadosNovos = dadosAuditoriaMapper.deDepartamento(salvo);

        RegistrarAuditoriaInput auditoriaInput = new RegistrarAuditoriaInput(RecursoAuditoria.DEPARTAMENTO, salvo.getId().toString(), AcaoAuditoria.ATUALIZAR, dadosAnteriores, dadosNovos);

        registrarAuditoriaUseCase.registrarAuditoria(auditoriaInput);

        return salvo;
    }
}
