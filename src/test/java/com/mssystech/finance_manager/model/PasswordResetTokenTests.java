package com.mssystech.finance_manager.model;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordResetTokenTests {

    @Test
    void deveCriarTokenComConstrutorVazio() {

        PasswordResetToken token = new PasswordResetToken();

        assertNull(token.getId());
        assertNull(token.getTokenHash());
        assertNull(token.getUsuario());
        assertNull(token.getExpiresAt());
        assertFalse(token.isUsed());
    }

    @Test
    void deveCriarTokenComConstrutorCompleto() {

        Usuario usuario = new Usuario(
                "Utilizador Teste",
                "teste@gmail.com",
                "senha123"
        );

        LocalDateTime expiracao = LocalDateTime.now().plusMinutes(15);

        PasswordResetToken token = new PasswordResetToken(
                "hash-do-token",
                usuario,
                expiracao
        );

        assertEquals("hash-do-token", token.getTokenHash());
        assertEquals(usuario, token.getUsuario());
        assertEquals(expiracao, token.getExpiresAt());
        assertFalse(token.isUsed());
    }

    @Test
    void deveActualizarTokenHash() {

        PasswordResetToken token = new PasswordResetToken();

        token.setTokenHash("novo-hash");

        assertEquals("novo-hash", token.getTokenHash());
    }

    @Test
    void deveActualizarUsuario() {

        PasswordResetToken token = new PasswordResetToken();

        Usuario usuario = new Usuario(
                "Utilizador Teste",
                "teste@gmail.com",
                "senha123"
        );

        token.setUsuario(usuario);

        assertEquals(usuario, token.getUsuario());
    }

    @Test
    void deveActualizarDataDeExpiracao() {

        PasswordResetToken token = new PasswordResetToken();

        LocalDateTime expiracao = LocalDateTime.now().plusHours(1);

        token.setExpiresAt(expiracao);

        assertEquals(expiracao, token.getExpiresAt());
    }

    @Test
    void deveMarcarTokenComoUtilizado() {

        PasswordResetToken token = new PasswordResetToken();

        token.setUsed(true);

        assertTrue(token.isUsed());
    }

    @Test
    void devePermitirMarcarTokenComoNaoUtilizado() {

        PasswordResetToken token = new PasswordResetToken();

        token.setUsed(true);
        token.setUsed(false);

        assertFalse(token.isUsed());
    }
}

