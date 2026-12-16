package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.SessaoAutenticacaoEntity;

public interface SessaoAutenticacaoJpaRepository extends JpaRepository<SessaoAutenticacaoEntity, UUID>{

}
