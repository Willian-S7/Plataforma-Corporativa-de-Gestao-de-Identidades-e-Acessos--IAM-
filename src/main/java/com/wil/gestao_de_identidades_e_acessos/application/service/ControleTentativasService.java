package com.wil.gestao_de_identidades_e_acessos.application.service;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.config.PoliticaAutenticacao;

@Service
public class ControleTentativasService {

    private final PoliticaAutenticacao politicaAutenticacao;

    public ControleTentativasService(PoliticaAutenticacao politicaAutenticacao) {
        this.politicaAutenticacao = politicaAutenticacao;
    }

    public boolean registrarFalha(Usuario usuario, Instant agora) {

        if (usuario.getStatus() != StatusUsuario.ATIVO) {
            return false;
        }
        usuario.setTentativasFalhas(usuario.getTentativasFalhas() + 1);

        if(usuario.getTentativasFalhas() >= politicaAutenticacao.limiteTentativas()){
            usuario.setStatus(StatusUsuario.BLOQUEADO);
            usuario.setBloqueadoAte(agora.plus(politicaAutenticacao.duracaoBloqueio()));
            return true;
        }

        return false;
    }

}
