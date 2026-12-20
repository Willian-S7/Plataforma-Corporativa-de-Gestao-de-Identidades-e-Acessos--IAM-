package com.wil.gestao_de_identidades_e_acessos.infrastructure.email;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.application.port.EmailRecuperacaoSenhaSender;

@Component
public class SmtpEmailRecuperacaoSenhaSender implements EmailRecuperacaoSenhaSender{

    private final JavaMailSender javaMailSender;
    private final String remetente;
    private final String urlRecuperacao;

    public SmtpEmailRecuperacaoSenhaSender(JavaMailSender javaMailSender, @Value("${iam.email.remetente}") String remetente, @Value("${iam.recuperacao-senha.url}") String urlRecuperacao) {
        this.javaMailSender = javaMailSender;
        this.remetente = remetente;
        this.urlRecuperacao = urlRecuperacao;
    }

    @Override
    public void enviar(String email, String tokenOriginal, Instant expiraEm) {
        String link = urlRecuperacao + "?token=" + tokenOriginal;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss").withZone(ZoneId.of("America/Sao_Paulo"));

        String expiraFormatado = formatter.format(expiraEm);

        SimpleMailMessage mensagem = new SimpleMailMessage();
        mensagem.setFrom(remetente);
        mensagem.setTo(email);
        mensagem.setSubject("Recuperação de senha - IAM");
        mensagem.setText("""
            Olá!
            Recebemos uma solicitação para redefinir sua senha.

            Acesse o link abaixo para cadastrar uma nova senha.

            %s

            Este link é válido até %s.

            Caso não tenha solicitado a recuperação de senha,
            ignore este email.

            Atenciosamente,
            Equipe Gestão de Acessos - IAM
            """.formatted(link, expiraFormatado));
        
        javaMailSender.send(mensagem);
    }    
}
