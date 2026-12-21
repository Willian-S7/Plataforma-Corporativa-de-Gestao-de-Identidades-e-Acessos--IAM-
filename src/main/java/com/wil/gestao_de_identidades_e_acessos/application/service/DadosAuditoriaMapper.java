package com.wil.gestao_de_identidades_e_acessos.application.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.domain.model.Departamento;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

@Component
public class DadosAuditoriaMapper {

    public Map<String, Object> deDepartamento(Departamento departamento) {
        Map<String, Object> map = new HashMap<>();
        map.put("nome", departamento.getNome());
        map.put("descricao", departamento.getDescricao());
        map.put("ativo", departamento.isAtivo());

        return map;
    }

    public Map<String, Object> deUsuario(Usuario usuario) {
        Map<String, Object> map = new HashMap<>();
        map.put("nome", usuario.getNome());
        map.put("descricao", usuario.getEmail());
        map.put("status", usuario.getStatus());
        map.put("departamento_id", usuario.getDepartamentoId());

        return map;
    }

    public Map<String, Object> deGrupo(Grupo grupo) {
        Map<String, Object> map = new HashMap<>();
        map.put("nome", grupo.getNome());
        map.put("descricao", grupo.getDescricao());
        map.put("ativo", grupo.isAtivo());

        return map;
    }

    public Map<String, Object> deRole(Role role) {
        Map<String, Object> map = new HashMap<>();
        map.put("codigo", role.getCodigo());
        map.put("nome", role.getNome());
        map.put("descricao", role.getDescricao());
        map.put("ativo", role.isAtivo());

        return map;
    }

}
