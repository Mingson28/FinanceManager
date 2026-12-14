package com.mssystech.finance_manager.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.mssystech.finance_manager.dto.ForgotPasswordRequest;
import com.mssystech.finance_manager.dto.ResetPasswordRequest;
import com.mssystech.finance_manager.service.PasswordResetService;

class PasswordResetControllerTests {

    private PasswordResetService passwordResetService;
    private PasswordResetController passwordResetController;

    @BeforeEach
    void configurar() {

        passwordResetService = mock(PasswordResetService.class);

        passwordResetController =
                new PasswordResetController(passwordResetService);
    }

    @Test
    void deveSolicitarRecuperacaoComSucesso() {

        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("mingson@gmail.com");

        ResponseEntity<Map<String, String>> resposta =
                passwordResetController.solicitarRecuperacao(request);

        assertEquals(HttpStatus.OK, resposta.getStatusCode());

        assertEquals(
                "Se o email estiver registado, receberá um link de recuperação.",
                resposta.getBody().get("mensagem")
        );

        verify(passwordResetService).solicitarRecuperacao(request);
    }

    @Test
    void deveRedefinirSenhaComSucesso() {

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("token-teste");
        request.setNovaSenha("NovaSenha123");

        ResponseEntity<Map<String, String>> resposta =
                passwordResetController.redefinirSenha(request);

        assertEquals(HttpStatus.OK, resposta.getStatusCode());

        assertEquals(
                "Palavra-passe redefinida com sucesso.",
                resposta.getBody().get("mensagem")
        );

        verify(passwordResetService).redefinirSenha(request);
    }
}
