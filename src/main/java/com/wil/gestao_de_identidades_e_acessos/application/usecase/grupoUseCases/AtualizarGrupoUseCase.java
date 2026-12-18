package com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.AtualizarGrupoInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.GrupoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoJaExistsException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;

import jakarta.transaction.Transactional;

@Service
public class AtualizarGrupoUseCase {

    private final GrupoRepository grupoRepository;
    private final BuscarGrupoUseCase buscarGrupoUseCase;

    public AtualizarGrupoUseCase(GrupoRepository grupoRepository, BuscarGrupoUseCase buscarGrupoUseCase) {
        this.grupoRepository = grupoRepository;
        this.buscarGrupoUseCase = buscarGrupoUseCase;
    }

    @Transactional
    public Grupo atualizarGrupo(AtualizarGrupoInput input) {

        Grupo grupo = buscarGrupoUseCase.buscarGrupoPorId(input.id());

        boolean duplicidade = grupoRepository.existsByNomeIgnoreCaseAndIdNot(input.nome(), input.id());

        if(!grupo.isAtivo()) {
            throw new GrupoInativoException("Grupo está inativo");
        }

        if (duplicidade){
            throw new GrupoJaExistsException("Grupo já existe");
        }

        grupo.setNome(input.nome());
        grupo.setDescricao(input.descricao());
        return grupoRepository.save(grupo);
    }
}
