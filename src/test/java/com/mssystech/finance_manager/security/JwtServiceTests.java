package com.mssystech.finance_manager.security;

import java.lang.reflect.Field;
import java.util.Base64;
import java.util.Date;

import javax.crypto.SecretKey;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class JwtServiceTests {

    private JwtService jwtService;

    private String secret;

    @BeforeEach
    void configurar() throws Exception {

        jwtService = new JwtService();

        // Chave de teste com 256 bits (32 bytes)
        byte[] keyBytes = new byte[32];

        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) (i + 1);
        }

        secret = Base64.getEncoder().encodeToString(keyBytes);

        definirCampo("secret", secret);
        definirCampo("expiration", 86400000L);
    }

    private void definirCampo(String nome, Object valor)
            throws Exception {

        Field campo = JwtService.class.getDeclaredField(nome);

        campo.setAccessible(true);
        campo.set(jwtService, valor);
    }

    @Test
    void deveGerarTokenComEmailDoUtilizador() {

        String token = jwtService.gerarToken("teste@gmail.com");

        assertNotNull(token);
        assertFalse(token.isBlank());

        assertEquals(
                "teste@gmail.com",
                jwtService.extrairEmail(token)
        );
    }

    @Test
    void deveExtrairEmailDeTokenValido() {

        String token = jwtService.gerarToken("usuario@gmail.com");

        String email = jwtService.extrairEmail(token);

        assertEquals("usuario@gmail.com", email);
    }

    @Test
    void deveValidarTokenCorrecto() {

        String token = jwtService.gerarToken("teste@gmail.com");

        assertTrue(jwtService.validarToken(token));
    }

    @Test
    void naoDeveValidarTokenInvalido() {

        String token = "token.invalido";

        assertFalse(jwtService.validarToken(token));
    }

    @Test
    void naoDeveValidarTokenExpirado() throws Exception {

        definirCampo("expiration", -1000L);

        String token = jwtService.gerarToken("teste@gmail.com");

        assertFalse(jwtService.validarToken(token));
    }

    @Test
    void naoDeveValidarTokenAssinadoComOutraChave() {

        String token = jwtService.gerarToken("teste@gmail.com");

        byte[] outraChaveBytes = new byte[32];

        for (int i = 0; i < outraChaveBytes.length; i++) {
            outraChaveBytes[i] = (byte) (i + 50);
        }

        SecretKey outraChave = Keys.hmacShaKeyFor(outraChaveBytes);

        String tokenOutraChave = Jwts.builder()
                .subject("teste@gmail.com")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(outraChave)
                .compact();

        assertFalse(jwtService.validarToken(tokenOutraChave));
    }
}
