package com.mssystech.finance_manager.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class LoginRequestTests {

    @Test
    void deveCriarLoginRequestComConstrutorVazio() {

        LoginRequest request = new LoginRequest();

        assertNull(request.getEmail());
        assertNull(request.getSenha());
    }

    @Test
    void deveCriarLoginRequestComConstrutorComParametros() {

        LoginRequest request = new LoginRequest(
                "teste@gmail.com",
                "123456"
        );

        assertEquals("teste@gmail.com", request.getEmail());
        assertEquals("123456", request.getSenha());
    }

    @Test
    void deveAtualizarEmailESenhaComSetters() {

        LoginRequest request = new LoginRequest();

        request.setEmail("novo@gmail.com");
        request.setSenha("novaSenha123");

        assertEquals("novo@gmail.com", request.getEmail());
        assertEquals("novaSenha123", request.getSenha());
    }
}
