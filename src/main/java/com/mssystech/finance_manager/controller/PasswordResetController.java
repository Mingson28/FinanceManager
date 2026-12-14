package com.mssystech.finance_manager.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mssystech.finance_manager.dto.ForgotPasswordRequest;
import com.mssystech.finance_manager.dto.ResetPasswordRequest;
import com.mssystech.finance_manager.service.PasswordResetService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(
            PasswordResetService passwordResetService) {

        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> solicitarRecuperacao(
            @Valid @RequestBody ForgotPasswordRequest request) {

        passwordResetService.solicitarRecuperacao(request);

        return ResponseEntity.ok(
                Map.of(
                        "mensagem",
                        "Se o email estiver registado, receberá um link de recuperação."
                )
        );
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> redefinirSenha(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.redefinirSenha(request);

        return ResponseEntity.ok(
                Map.of(
                        "mensagem",
                        "Palavra-passe redefinida com sucesso."
                )
        );
    }
}
