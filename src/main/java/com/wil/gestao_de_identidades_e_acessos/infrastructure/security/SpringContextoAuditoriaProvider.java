package com.wil.gestao_de_identidades_e_acessos.infrastructure.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.ContextoAuditoria;
import com.wil.gestao_de_identidades_e_acessos.application.port.ContextoAuditoriaProvider;

@Component
public class SpringContextoAuditoriaProvider implements ContextoAuditoriaProvider{

    @Override
    public ContextoAuditoria obterContexto() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        Long usuarioResponsavelId = null;

        if (authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof Jwt jwt){
            usuarioResponsavelId = Long.parseLong(jwt.getSubject());
        }

        String ipOrigem = null;
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();

        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            ipOrigem = servletAttributes.getRequest().getRemoteAddr();
        }

        return new ContextoAuditoria(usuarioResponsavelId, ipOrigem);
    }

}
