package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.adapter;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.wil.gestao_de_identidades_e_acessos.application.port.SessaoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.SessaoAutenticacaoEntity;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper.SessaoAutenticacaoMapper;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository.SessaoAutenticacaoJpaRepository;

@Repository
public class SessaoAutenticacaoAdapter implements SessaoAutenticacaoRepository {

    private final SessaoAutenticacaoJpaRepository sessaoAutenticacaoJpaRepository;
    private final SessaoAutenticacaoMapper sessaoAutenticacaoMapper;

    public SessaoAutenticacaoAdapter (SessaoAutenticacaoJpaRepository sessaoAutenticacaoJpaRepository, SessaoAutenticacaoMapper sessaoAutenticacaoMapper) {
        this.sessaoAutenticacaoJpaRepository = sessaoAutenticacaoJpaRepository;
        this.sessaoAutenticacaoMapper = sessaoAutenticacaoMapper;
    }

    @Override
    public SessaoAutenticacao save(SessaoAutenticacao sessao) {
        SessaoAutenticacaoEntity entity = sessaoAutenticacaoMapper.toEntity(sessao);
        SessaoAutenticacaoEntity salvo = sessaoAutenticacaoJpaRepository.save(entity);
        return sessaoAutenticacaoMapper.toDomain(salvo);
    }

    @Override
    public Optional<SessaoAutenticacao> findById(UUID idSessao) {
        return sessaoAutenticacaoJpaRepository.findById(idSessao).map(sessao -> sessaoAutenticacaoMapper.toDomain(sessao));
    }

    @Override
    public Optional<SessaoAutenticacao> findByIdForUpdate(UUID idSessao) {
        return sessaoAutenticacaoJpaRepository.findByIdForUpdate(idSessao)
        .map(sessao -> sessaoAutenticacaoMapper.toDomain(sessao));
    }

    @Override
    public int revogarSessoesAtivasPorUsuario(Long usuarioId, Instant agora) {
        return sessaoAutenticacaoJpaRepository.revogarSessoesAtivasPorUsuario(usuarioId, agora);
    }

    @Override
    public Optional<Long> buscarUsuarioIdPorSessaoId(UUID sessaoId) {
        return  sessaoAutenticacaoJpaRepository.buscarUsuarioIdPorSessaoId(sessaoId);
    }

    @Override
public List<SessaoAutenticacao> buscarSessoesAtivasPorUsuario(
        Long usuarioId, Instant agora) {

    return sessaoAutenticacaoJpaRepository
            .buscarSessoesAtivasPorUsuario(usuarioId, agora)
            .stream()
            .map(sessaoAutenticacaoMapper::toDomain)
            .toList();
}
}
