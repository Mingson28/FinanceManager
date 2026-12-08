
package com.mssystech.finance_manager.controller;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mssystech.finance_manager.dto.LoginRequest;
import com.mssystech.finance_manager.dto.LoginResponse;
import com.mssystech.finance_manager.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        Optional<LoginResponse> resposta =
            authService.login(request);

        if (resposta.isPresent()) {
            return ResponseEntity.ok(resposta.get());
        }

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Email ou senha incorretos.");
    }
}
