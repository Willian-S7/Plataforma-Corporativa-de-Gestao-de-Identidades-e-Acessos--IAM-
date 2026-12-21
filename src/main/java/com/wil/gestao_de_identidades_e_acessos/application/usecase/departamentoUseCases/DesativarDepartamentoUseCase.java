package com.wil.gestao_de_identidades_e_acessos.application.usecase.departamentoUseCases;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarAuditoriaInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.DepartamentoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.service.DadosAuditoriaMapper;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.auditoriaUseCases.RegistrarAuditoriaUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.AcaoAuditoria;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.RecursoAuditoria;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.departamentoException.DepartamentoInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Departamento;

import jakarta.transaction.Transactional;

@Service 
public class DesativarDepartamentoUseCase {

    private final DepartamentoRepository departamentoRepository;
    private final BuscarDepartamentoUseCase buscarDepartamentoUseCase;
    private final RegistrarAuditoriaUseCase registrarAuditoriaUseCase;
    private final DadosAuditoriaMapper dadosAuditoriaMapper;


    public DesativarDepartamentoUseCase(DepartamentoRepository departamentoRepository, BuscarDepartamentoUseCase buscarDepartamentoUseCase, DadosAuditoriaMapper dadosAuditoriaMapper, RegistrarAuditoriaUseCase registrarAuditoriaUseCase) {
        this.buscarDepartamentoUseCase = buscarDepartamentoUseCase;
        this.departamentoRepository = departamentoRepository;
        this.dadosAuditoriaMapper = dadosAuditoriaMapper;
        this.registrarAuditoriaUseCase = registrarAuditoriaUseCase;
    }

    @Transactional
    public Departamento desativarDepartamento(Long id) {
        Departamento departamento = buscarDepartamentoUseCase.buscarDepartamentoById(id);

        if(!departamento.isAtivo()) {
            throw new DepartamentoInativoException("Departamento já inativo");
        }
        
        Map<String, Object> dadosAnteriores = dadosAuditoriaMapper.deDepartamento(departamento);

        departamento.setAtivo(false);
        Departamento salvo = departamentoRepository.save(departamento);

        Map<String, Object> dadosNovos = dadosAuditoriaMapper.deDepartamento(salvo);

        RegistrarAuditoriaInput auditoriaInput = new RegistrarAuditoriaInput(RecursoAuditoria.DEPARTAMENTO, salvo.getId().toString(), AcaoAuditoria.ATUALIZAR, dadosAnteriores, dadosNovos);

        registrarAuditoriaUseCase.registrarAuditoria(auditoriaInput);

        return salvo;
    }
}
