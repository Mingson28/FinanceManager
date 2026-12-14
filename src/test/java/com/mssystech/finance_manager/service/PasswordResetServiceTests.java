package com.mssystech.finance_manager.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.mssystech.finance_manager.dto.ForgotPasswordRequest;
import com.mssystech.finance_manager.dto.ResetPasswordRequest;
import com.mssystech.finance_manager.model.PasswordResetToken;
import com.mssystech.finance_manager.model.Usuario;
import com.mssystech.finance_manager.repository.PasswordResetTokenRepository;
import com.mssystech.finance_manager.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTests {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailService emailService;

    @Mock
    private PasswordResetRateLimiter rateLimiter;

    @InjectMocks
    private PasswordResetService passwordResetService;

    @Test
    void deveSolicitarRecuperacaoParaEmailRegistado() {

        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("teste@gmail.com");

        Usuario usuario = mock(Usuario.class);

        when(rateLimiter.permitirPedido("teste@gmail.com"))
                .thenReturn(true);

        when(usuarioRepository.findByEmail("teste@gmail.com"))
                .thenReturn(Optional.of(usuario));

        when(usuario.getId()).thenReturn(1L);
        when(usuario.getEmail()).thenReturn("teste@gmail.com");

        ReflectionTestUtils.setField(
                passwordResetService,
                "frontendUrl",
                "http://localhost:5173"
        );

        passwordResetService.solicitarRecuperacao(request);

        verify(tokenRepository).deleteByUsuarioId(1L);
        verify(tokenRepository).save(any(PasswordResetToken.class));

        verify(emailService).enviarEmailRecuperacao(
                eq("teste@gmail.com"),
                contains("/redefinir-senha?token=")
        );
    }

    @Test
    void naoDeveEnviarEmailQuandoEnderecoNaoEstaRegistado() {

        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("inexistente@gmail.com");

        when(rateLimiter.permitirPedido("inexistente@gmail.com"))
                .thenReturn(true);

        when(usuarioRepository.findByEmail("inexistente@gmail.com"))
                .thenReturn(Optional.empty());

        passwordResetService.solicitarRecuperacao(request);

        verify(usuarioRepository)
                .findByEmail("inexistente@gmail.com");

        verifyNoInteractions(tokenRepository);
        verifyNoInteractions(emailService);
    }

    @Test
    void naoDeveProcessarPedidoQuandoLimiteFoiAtingido() {

        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("teste@gmail.com");

        when(rateLimiter.permitirPedido("teste@gmail.com"))
                .thenReturn(false);

        passwordResetService.solicitarRecuperacao(request);

        verifyNoInteractions(usuarioRepository);
        verifyNoInteractions(tokenRepository);
        verifyNoInteractions(emailService);
    }

    @Test
    void deveNormalizarEmailAntesDeSolicitarRecuperacao() {

        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("  TESTE@GMAIL.COM  ");

        when(rateLimiter.permitirPedido("teste@gmail.com"))
                .thenReturn(false);

        passwordResetService.solicitarRecuperacao(request);

        verify(rateLimiter).permitirPedido("teste@gmail.com");
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void deveRedefinirSenhaComTokenValido() throws Exception {

        String token = "token-de-teste";
        String tokenHash = calcularHash(token);

        Usuario usuario = new Usuario(
                "Utilizador Teste",
                "teste@gmail.com",
                "senhaAntiga"
        );

        PasswordResetToken resetToken = new PasswordResetToken(
                tokenHash,
                usuario,
                LocalDateTime.now().plusMinutes(15)
        );

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken(token);
        request.setNovaSenha("NovaSenha123");

        when(tokenRepository.findByTokenHash(tokenHash))
                .thenReturn(Optional.of(resetToken));

        when(passwordEncoder.encode("NovaSenha123"))
                .thenReturn("senhaCodificada");

        passwordResetService.redefinirSenha(request);

        assertEquals("senhaCodificada", usuario.getSenha());

        verify(usuarioRepository).save(usuario);
        verify(tokenRepository).save(resetToken);

        assertEquals(true, resetToken.isUsed());
    }

    @Test
    void naoDeveRedefinirSenhaComTokenInexistente() throws Exception {

        String token = "token-invalido";
        String tokenHash = calcularHash(token);

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken(token);
        request.setNovaSenha("NovaSenha123");

        when(tokenRepository.findByTokenHash(tokenHash))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> passwordResetService.redefinirSenha(request)
        );

        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void naoDeveRedefinirSenhaComTokenJaUtilizado() throws Exception {

        String token = "token-utilizado";
        String tokenHash = calcularHash(token);

        Usuario usuario = new Usuario(
                "Utilizador Teste",
                "teste@gmail.com",
                "senhaAntiga"
        );

        PasswordResetToken resetToken = new PasswordResetToken(
                tokenHash,
                usuario,
                LocalDateTime.now().plusMinutes(15)
        );

        resetToken.setUsed(true);

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken(token);
        request.setNovaSenha("NovaSenha123");

        when(tokenRepository.findByTokenHash(tokenHash))
                .thenReturn(Optional.of(resetToken));

        assertThrows(
                IllegalArgumentException.class,
                () -> passwordResetService.redefinirSenha(request)
        );

        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void naoDeveRedefinirSenhaComTokenExpirado() throws Exception {

        String token = "token-expirado";
        String tokenHash = calcularHash(token);

        Usuario usuario = new Usuario(
                "Utilizador Teste",
                "teste@gmail.com",
                "senhaAntiga"
        );

        PasswordResetToken resetToken = new PasswordResetToken(
                tokenHash,
                usuario,
                LocalDateTime.now().minusMinutes(15)
        );

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken(token);
        request.setNovaSenha("NovaSenha123");

        when(tokenRepository.findByTokenHash(tokenHash))
                .thenReturn(Optional.of(resetToken));

        assertThrows(
                IllegalArgumentException.class,
                () -> passwordResetService.redefinirSenha(request)
        );

        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(usuarioRepository);
    }

    private String calcularHash(String token) throws Exception {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        byte[] hash = digest.digest(
                token.getBytes(StandardCharsets.UTF_8)
        );

        return Base64.getEncoder().encodeToString(hash);
    }
}
