package com.wil.gestao_de_identidades_e_acessos.application.port;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.ContextoAuditoria;

public interface ContextoAuditoriaProvider {
    
ContextoAuditoria obterContexto();
}
