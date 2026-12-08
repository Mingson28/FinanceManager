package com.mssystech.finance_manager.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class RegisterRequestTests {

    @Test
    void deveCriarRegisterRequestComConstrutorVazio() {

        RegisterRequest request = new RegisterRequest();

        assertNull(request.getNome());
        assertNull(request.getEmail());
        assertNull(request.getSenha());
    }

    @Test
    void deveCriarRegisterRequestComConstrutorComParametros() {

        RegisterRequest request = new RegisterRequest(
                "Mingson",
                "teste@gmail.com",
                "123456"
        );

        assertEquals("Mingson", request.getNome());
        assertEquals("teste@gmail.com", request.getEmail());
        assertEquals("123456", request.getSenha());
    }

    @Test
    void deveAtualizarCamposComSetters() {

        RegisterRequest request = new RegisterRequest();

        request.setNome("Novo Nome");
        request.setEmail("novo@gmail.com");
        request.setSenha("novaSenha123");

        assertEquals("Novo Nome", request.getNome());
        assertEquals("novo@gmail.com", request.getEmail());
        assertEquals("novaSenha123", request.getSenha());
    }
}
