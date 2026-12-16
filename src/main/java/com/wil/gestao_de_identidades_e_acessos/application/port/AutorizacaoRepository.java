package com.wil.gestao_de_identidades_e_acessos.application.port;

import java.util.Set;

public interface AutorizacaoRepository {

    Set<String> buscarRolesPorUsuarioId(Long usuarioId);

    Set<String> buscarPermissoesPorUsuarioId(Long usuarioId);

}
