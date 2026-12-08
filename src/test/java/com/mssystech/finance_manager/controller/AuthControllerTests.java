package com.mssystech.finance_manager.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.mssystech.finance_manager.dto.LoginRequest;
import com.mssystech.finance_manager.dto.LoginResponse;
import com.mssystech.finance_manager.service.AuthService;

class AuthControllerTests {

    private AuthService authService;
    private AuthController authController;

    @BeforeEach
    void configurar() {
        authService = mock(AuthService.class);
        authController = new AuthController(authService);
    }

    @Test
    void deveRealizarLoginComSucesso() {

        LoginRequest request = new LoginRequest(
                "mingson@gmail.com",
                "senha123"
        );

        LoginResponse loginResponse = new LoginResponse(
                1L,
                "Mingson",
                "mingson@gmail.com",
                "Login realizado com sucesso.",
                "token-jwt-teste"
        );

        when(authService.login(request))
                .thenReturn(Optional.of(loginResponse));

        ResponseEntity<?> resposta =
                authController.login(request);

        assertEquals(
                HttpStatus.OK,
                resposta.getStatusCode()
        );

        assertSame(
                loginResponse,
                resposta.getBody()
        );

        verify(authService).login(request);
    }

    @Test
    void deveRetornarErroQuandoCredenciaisForemInvalidas() {

        LoginRequest request = new LoginRequest(
                "mingson@gmail.com",
                "senha-errada"
        );

        when(authService.login(request))
                .thenReturn(Optional.empty());

        ResponseEntity<?> resposta =
                authController.login(request);

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                resposta.getStatusCode()
        );

        assertEquals(
                "Email ou senha incorretos.",
                resposta.getBody()
        );

        verify(authService).login(request);
    }
}
