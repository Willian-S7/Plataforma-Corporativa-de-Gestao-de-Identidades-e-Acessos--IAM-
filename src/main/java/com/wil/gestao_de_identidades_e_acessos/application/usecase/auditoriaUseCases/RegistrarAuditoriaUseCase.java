package com.wil.gestao_de_identidades_e_acessos.application.usecase.auditoriaUseCases;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.ContextoAuditoria;
import com.wil.gestao_de_identidades_e_acessos.application.dto.input.RegistrarAuditoriaInput;
import com.wil.gestao_de_identidades_e_acessos.application.port.ContextoAuditoriaProvider;
import com.wil.gestao_de_identidades_e_acessos.application.port.RegistroAuditoriaRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.RegistroAuditoria;

@Service
public class RegistrarAuditoriaUseCase {

    private final RegistroAuditoriaRepository registroAuditoriaRepository;
    private final ContextoAuditoriaProvider contextoAuditoriaProvider;

    public RegistrarAuditoriaUseCase(RegistroAuditoriaRepository registroAuditoriaRepository, ContextoAuditoriaProvider contextoAuditoriaProvider) {
        this.registroAuditoriaRepository = registroAuditoriaRepository;
        this.contextoAuditoriaProvider = contextoAuditoriaProvider;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void registrarAuditoria(RegistrarAuditoriaInput input){
        UUID id = UUID.randomUUID();
        Instant agora = Instant.now();
        
        ContextoAuditoria contexto = contextoAuditoriaProvider.obterContexto();

        RegistroAuditoria registro = new RegistroAuditoria(id, contexto.usuarioResponsavelId(), input.recurso(), input.recursoId(), input.acao(), input.dadosAnteriores(), input.dadosNovos(), contexto.ipOrigem(), agora);

        registroAuditoriaRepository.save(registro);
    }
}
