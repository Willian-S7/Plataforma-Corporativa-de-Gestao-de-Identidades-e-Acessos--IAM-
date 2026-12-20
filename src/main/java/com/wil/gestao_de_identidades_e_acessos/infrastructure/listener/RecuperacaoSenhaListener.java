package com.wil.gestao_de_identidades_e_acessos.infrastructure.listener;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.wil.gestao_de_identidades_e_acessos.application.event.RecuperacaoSenhaSolicitadaEvent;
import com.wil.gestao_de_identidades_e_acessos.application.port.EmailRecuperacaoSenhaSender;

@Component
public class RecuperacaoSenhaListener {

    private final EmailRecuperacaoSenhaSender emailRecuperacaoSenhaSender;

    public RecuperacaoSenhaListener(EmailRecuperacaoSenhaSender emailRecuperacaoSenhaSender) {
        this.emailRecuperacaoSenhaSender = emailRecuperacaoSenhaSender;
    }
    
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void aoSolicitarRecuperacao(RecuperacaoSenhaSolicitadaEvent event) {
        emailRecuperacaoSenhaSender.enviar(event.email(), event.tokenOriginal(), event.expiraEm());
    }
}
