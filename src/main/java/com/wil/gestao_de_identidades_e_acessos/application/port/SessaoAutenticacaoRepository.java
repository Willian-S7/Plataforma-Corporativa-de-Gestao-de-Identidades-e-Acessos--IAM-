package com.wil.gestao_de_identidades_e_acessos.application.port;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.wil.gestao_de_identidades_e_acessos.domain.model.SessaoAutenticacao;

public interface SessaoAutenticacaoRepository {

    SessaoAutenticacao save(SessaoAutenticacao sessao);

    Optional<SessaoAutenticacao> findById(UUID idSessao);

    Optional<SessaoAutenticacao> findByIdForUpdate(UUID idSessao);

    int revogarSessoesAtivasPorUsuario(Long usuarioId, Instant agora);

    Optional<Long> buscarUsuarioIdPorSessaoId(UUID sessaoId);

    List<SessaoAutenticacao> buscarSessoesAtivasPorUsuario(Long usuarioId, Instant agora);
}
