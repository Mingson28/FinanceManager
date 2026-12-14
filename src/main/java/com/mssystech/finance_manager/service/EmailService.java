
package com.mssystech.finance_manager.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remetente;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarEmailRecuperacao(
            String destinatario,
            String linkRecuperacao) {

        SimpleMailMessage mensagem = new SimpleMailMessage();

        mensagem.setFrom(remetente);
        mensagem.setTo(destinatario);
        mensagem.setSubject(
                "FinanceManager - Recuperação de palavra-passe"
        );

        mensagem.setText(
                "Olá,\n\n"
                + "Recebemos um pedido para redefinir a sua palavra-passe "
                + "no FinanceManager.\n\n"
                + "Para criar uma nova palavra-passe, aceda ao seguinte link:\n\n"
                + linkRecuperacao
                + "\n\n"
                + "Este link é válido durante 15 minutos e só pode ser utilizado uma vez.\n\n"
                + "Se não solicitou esta recuperação, ignore este e-mail.\n\n"
                + "Equipa FinanceManager"
        );

        logger.info("A iniciar envio de email de recuperação.");

        try {
            mailSender.send(mensagem);
            logger.info("Email de recuperação enviado com sucesso.");
        } catch (RuntimeException exception) {
            logger.error(
                    "Falha no envio do email de recuperação.",
                    exception
            );
            throw exception;
        }
    }
}
