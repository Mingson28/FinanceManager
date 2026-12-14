package com.mssystech.finance_manager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class EmailServiceTests {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @BeforeEach
    void configurarRemetente() {
        ReflectionTestUtils.setField(
                emailService,
                "remetente",
                "finance.manager@gmail.com"
        );
    }

    @Test
    void deveEnviarEmailDeRecuperacaoComDadosCorretos() {

        String destinatario = "utilizador@gmail.com";
        String link = "http://localhost:5173/redefinir-senha?token=abc123";

        emailService.enviarEmailRecuperacao(destinatario, link);

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage mensagem = captor.getValue();

        assertEquals(
                "finance.manager@gmail.com",
                mensagem.getFrom()
        );

        assertEquals(
                destinatario,
                mensagem.getTo()[0]
        );

        assertEquals(
                "FinanceManager - Recuperação de palavra-passe",
                mensagem.getSubject()
        );

        assertEquals(
                true,
                mensagem.getText().contains(link)
        );

        assertEquals(
                true,
                mensagem.getText().contains("15 minutos")
        );

        assertEquals(
                true,
                mensagem.getText().contains("Equipa FinanceManager")
        );

        verifyNoMoreInteractions(mailSender);
    }

    @Test
    void devePropagarExcecaoQuandoEnvioDeEmailFalha() {

        RuntimeException excecao =
                new RuntimeException("Falha na ligação ao servidor de email.");

        doThrow(excecao)
                .when(mailSender)
                .send(any(SimpleMailMessage.class));

        RuntimeException resultado = assertThrows(
                RuntimeException.class,
                () -> emailService.enviarEmailRecuperacao(
                        "utilizador@gmail.com",
                        "http://localhost:5173/redefinir-senha?token=abc123"
                )
        );

        assertEquals(excecao, resultado);

        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
