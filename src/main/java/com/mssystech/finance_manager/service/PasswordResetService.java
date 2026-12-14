
package com.mssystech.finance_manager.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mssystech.finance_manager.dto.ForgotPasswordRequest;
import com.mssystech.finance_manager.dto.ResetPasswordRequest;
import com.mssystech.finance_manager.model.PasswordResetToken;
import com.mssystech.finance_manager.model.Usuario;
import com.mssystech.finance_manager.repository.PasswordResetTokenRepository;
import com.mssystech.finance_manager.repository.UsuarioRepository;

@Service
public class PasswordResetService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final PasswordResetRateLimiter rateLimiter;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    public PasswordResetService(
            UsuarioRepository usuarioRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            PasswordResetRateLimiter rateLimiter) {

        this.usuarioRepository = usuarioRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.rateLimiter = rateLimiter;
    }

    @Transactional
    public void solicitarRecuperacao(ForgotPasswordRequest request) {

        String emailNormalizado = request.getEmail()
                .trim()
                .toLowerCase();

        if (!rateLimiter.permitirPedido(emailNormalizado)) {
            return;
        }

        usuarioRepository.findByEmail(emailNormalizado)
                .ifPresent(usuario -> {

                    tokenRepository.deleteByUsuarioId(usuario.getId());

                    String token = gerarToken();
                    String tokenHash = calcularHash(token);

                    PasswordResetToken resetToken =
                            new PasswordResetToken(
                                    tokenHash,
                                    usuario,
                                    LocalDateTime.now().plusMinutes(15)
                            );

                    tokenRepository.save(resetToken);

                    String link = frontendUrl
                            + "/redefinir-senha?token=" + token;

                    emailService.enviarEmailRecuperacao(
                            usuario.getEmail(),
                            link
                    );
                });
    }

    @Transactional
    public void redefinirSenha(ResetPasswordRequest request) {

        String tokenHash = calcularHash(request.getToken());

        PasswordResetToken resetToken = tokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Token inválido ou expirado."
                        )
                );

        if (resetToken.isUsed()
                || resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Token inválido ou expirado."
            );
        }

        Usuario usuario = resetToken.getUsuario();

        usuario.setSenha(
                passwordEncoder.encode(request.getNovaSenha())
        );

        usuarioRepository.save(usuario);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }

    private String gerarToken() {

        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String calcularHash(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "Não foi possível processar o token.",
                    exception
            );
        }
    }
}
