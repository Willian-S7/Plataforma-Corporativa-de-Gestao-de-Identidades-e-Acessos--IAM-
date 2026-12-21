package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.EventoAutenticacaoEntity;

public interface EventoAutenticacaoJpaRepository extends JpaRepository<EventoAutenticacaoEntity, UUID>, JpaSpecificationExecutor<EventoAutenticacaoEntity>{

}
