package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.specification;

import java.time.Instant;

import org.springframework.data.jpa.domain.Specification;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.TipoEventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.EventoAutenticacaoEntity;

public class EventoAutenticacaoSpecification {

    public static Specification<EventoAutenticacaoEntity> porUsuarioId(Long usuarioId) {
        if(usuarioId == null){
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("usuarioId"), usuarioId);
    }

    public static Specification<EventoAutenticacaoEntity> porTipo(TipoEventoAutenticacao tipo) {
        if(tipo == null){
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("tipo"), tipo);
    }

    public static Specification<EventoAutenticacaoEntity> porDataInicio(Instant dataInicio) {
        if(dataInicio == null){
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("criadoEm"), dataInicio);
    }

    public static Specification<EventoAutenticacaoEntity> porDataFim(Instant dataFim) {
        if(dataFim == null){
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("criadoEm"), dataFim);
    }
}
