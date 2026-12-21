package com.wil.gestao_de_identidades_e_acessos.application.port;

import com.wil.gestao_de_identidades_e_acessos.domain.model.RegistroAuditoria;

public interface RegistroAuditoriaRepository {

    RegistroAuditoria save(RegistroAuditoria registroAuditoria);
}
