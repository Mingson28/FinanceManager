package com.mssystech.finance_manager.security;

import java.lang.reflect.Field;
import java.util.Base64;
import java.util.Date;

import javax.crypto.SecretKey;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class JwtServiceTests {

    private JwtService jwtService;
    private String secret;
    private SecretKey chave;

    @BeforeEach
    void configurar() throws Exception {

        jwtService = new JwtService();

        // Chave de teste com 256 bits (32 bytes)
        byte[] keyBytes = new byte[32];

        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) (i + 1);
        }

        secret = Base64.getEncoder().encodeToString(keyBytes);
        chave = Keys.hmacShaKeyFor(keyBytes);

        definirCampo("secret", secret);
        definirCampo("expiration", 86400000L);
    }

    private void definirCampo(String nome, Object valor)
            throws Exception {

        Field campo = JwtService.class.getDeclaredField(nome);

        campo.setAccessible(true);
        campo.set(jwtService, valor);
    }

    private String gerarTokenSemEmail() {

        Date agora = new Date();

        return Jwts.builder()
                .issuedAt(agora)
                .expiration(new Date(agora.getTime() + 60000))
                .signWith(chave)
                .compact();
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
    void deveRemoverEspacosDoEmailAoGerarToken() {

        String token = jwtService.gerarToken("  teste@gmail.com  ");

        assertEquals(
                "teste@gmail.com",
                jwtService.extrairEmail(token)
        );
    }

    @Test
    void deveValidarTokenCorrecto() {

        String token = jwtService.gerarToken("teste@gmail.com");

        assertTrue(jwtService.validarToken(token));
    }

    @Test
    void naoDeveValidarTokenNulo() {

        assertFalse(jwtService.validarToken(null));
    }

    @Test
    void naoDeveValidarTokenVazio() {

        assertFalse(jwtService.validarToken(""));
    }

    @Test
    void naoDeveValidarTokenApenasComEspacos() {

        assertFalse(jwtService.validarToken("   "));
    }

    @Test
    void naoDeveValidarTokenInvalido() {

        assertFalse(jwtService.validarToken("token.invalido"));
    }

    @Test
    void naoDeveValidarTokenExpirado() {

        Date agora = new Date();

        String tokenExpirado = Jwts.builder()
                .subject("teste@gmail.com")
                .issuedAt(new Date(agora.getTime() - 10000))
                .expiration(new Date(agora.getTime() - 5000))
                .signWith(chave)
                .compact();

        assertFalse(jwtService.validarToken(tokenExpirado));
    }

    @Test
    void naoDeveValidarTokenAssinadoComOutraChave() {

        String token = jwtService.gerarToken("teste@gmail.com");

        byte[] outraChaveBytes = new byte[32];

        for (int i = 0; i < outraChaveBytes.length; i++) {
            outraChaveBytes[i] = (byte) (i + 50);
        }

        SecretKey outraChave =
                Keys.hmacShaKeyFor(outraChaveBytes);

        String tokenOutraChave = Jwts.builder()
                .subject("teste@gmail.com")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(outraChave)
                .compact();

        assertFalse(jwtService.validarToken(tokenOutraChave));
    }

    @Test
    void naoDeveValidarTokenSemEmail() {

        String token = gerarTokenSemEmail();

        assertFalse(jwtService.validarToken(token));
    }

    @Test
    void naoDeveExtrairEmailDeTokenSemSubject() {

        String token = gerarTokenSemEmail();

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtService.extrairEmail(token)
        );
    }

    @Test
    void naoDeveExtrairEmailDeTokenNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtService.extrairEmail(null)
        );
    }

    @Test
    void naoDeveExtrairEmailDeTokenVazio() {

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtService.extrairEmail("")
        );
    }

    @Test
    void naoDeveGerarTokenComEmailNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtService.gerarToken(null)
        );
    }

    @Test
    void naoDeveGerarTokenComEmailVazio() {

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtService.gerarToken("")
        );
    }

    @Test
    void naoDeveGerarTokenComEmailApenasComEspacos() {

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtService.gerarToken("   ")
        );
    }

    @Test
    void naoDeveGerarTokenComDuracaoZero() throws Exception {

        definirCampo("expiration", 0L);

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtService.gerarToken("teste@gmail.com")
        );
    }

    @Test
    void naoDeveGerarTokenComDuracaoNegativa() throws Exception {

        definirCampo("expiration", -1000L);

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtService.gerarToken("teste@gmail.com")
        );
    }

    @Test
    void naoDeveGerarTokenComChaveNula() throws Exception {

        definirCampo("secret", null);

        assertThrows(
                IllegalStateException.class,
                () -> jwtService.gerarToken("teste@gmail.com")
        );
    }

    @Test
    void naoDeveGerarTokenComChaveVazia() throws Exception {

        definirCampo("secret", "   ");

        assertThrows(
                IllegalStateException.class,
                () -> jwtService.gerarToken("teste@gmail.com")
        );
    }

    @Test
    void naoDeveGerarTokenComChaveBase64Invalida() throws Exception {

        definirCampo("secret", "%%%");

        assertThrows(
                IllegalStateException.class,
                () -> jwtService.gerarToken("teste@gmail.com")
        );
    }

    @Test
    void naoDeveGerarTokenComChaveCriptograficaCurta() throws Exception {

        byte[] chaveCurta = new byte[8];

        String chaveBase64 =
                Base64.getEncoder().encodeToString(chaveCurta);

        definirCampo("secret", chaveBase64);

        assertThrows(
                IllegalStateException.class,
                () -> jwtService.gerarToken("teste@gmail.com")
        );
    }
}
