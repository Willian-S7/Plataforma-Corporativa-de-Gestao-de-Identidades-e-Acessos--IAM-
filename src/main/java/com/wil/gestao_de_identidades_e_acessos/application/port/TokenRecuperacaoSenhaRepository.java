package com.wil.gestao_de_identidades_e_acessos.application.port;

import java.time.Instant;
import java.util.Optional;

import com.wil.gestao_de_identidades_e_acessos.domain.model.TokenRecuperacaoSenha;

public interface TokenRecuperacaoSenhaRepository {

    TokenRecuperacaoSenha save(TokenRecuperacaoSenha token);

    Optional<Long> buscarUsuarioIdPorTokenHash(String tokenHash);

    Optional<TokenRecuperacaoSenha> findByTokenHashForUpdate(String tokenHash);

    int revogarTokensAtivosPorUsuario(Long usuarioId, Instant agora);

}
