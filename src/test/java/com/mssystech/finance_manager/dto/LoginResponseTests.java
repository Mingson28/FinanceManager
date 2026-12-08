package com.mssystech.finance_manager.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class LoginResponseTests {

    @Test
    void deveCriarLoginResponseComConstrutorVazio() {

        LoginResponse response = new LoginResponse();

        assertNull(response.getId());
        assertNull(response.getNome());
        assertNull(response.getEmail());
        assertNull(response.getMensagem());
        assertNull(response.getToken());
    }

    @Test
    void deveCriarLoginResponseComConstrutorComParametros() {

        LoginResponse response = new LoginResponse(
                1L,
                "Mingson",
                "teste@gmail.com",
                "Login realizado com sucesso!",
                "token123"
        );

        assertEquals(1L, response.getId());
        assertEquals("Mingson", response.getNome());
        assertEquals("teste@gmail.com", response.getEmail());
        assertEquals("Login realizado com sucesso!", response.getMensagem());
        assertEquals("token123", response.getToken());
    }

    @Test
    void deveAtualizarCamposComSetters() {

        LoginResponse response = new LoginResponse();

        response.setId(2L);
        response.setNome("Novo Nome");
        response.setEmail("novo@gmail.com");
        response.setMensagem("Autenticação concluída!");
        response.setToken("novoToken456");

        assertEquals(2L, response.getId());
        assertEquals("Novo Nome", response.getNome());
        assertEquals("novo@gmail.com", response.getEmail());
        assertEquals("Autenticação concluída!", response.getMensagem());
        assertEquals("novoToken456", response.getToken());
    }
}

