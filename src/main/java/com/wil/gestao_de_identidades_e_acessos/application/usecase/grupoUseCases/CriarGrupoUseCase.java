package com.wil.gestao_de_identidades_e_acessos.application.usecase.grupoUseCases;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.CriarGrupoInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.GrupoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoJaExistsException;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;

import jakarta.transaction.Transactional;

@Service
public class CriarGrupoUseCase {

    private final GrupoRepository grupoRepository;

    public CriarGrupoUseCase (GrupoRepository grupoRepository) {
        this.grupoRepository = grupoRepository;
    }
    @Transactional
    public Grupo criarGrupo(CriarGrupoInput input) {

        Grupo grupo = new Grupo();

        if (grupoRepository.existsByNomeIgnoreCase(input.nome())) {
            throw new GrupoJaExistsException("Grupo já cadastrado");
        }

        grupo.setNome(input.nome());
        grupo.setDescricao(input.descricao());
        grupo.setAtivo(true);
        grupo.setDataCriacao(Instant.now());

        return grupoRepository.save(grupo);
    }

}
