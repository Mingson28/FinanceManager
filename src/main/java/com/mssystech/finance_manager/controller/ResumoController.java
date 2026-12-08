package com.mssystech.finance_manager.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mssystech.finance_manager.service.ResumoService;

@RestController
@RequestMapping("/api/resumo")
public class ResumoController {

    private final ResumoService resumoService;

    public ResumoController(ResumoService resumoService) {
        this.resumoService = resumoService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> obterResumo(
            Authentication authentication) {

        String email = authentication.getName();

        Map<String, Object> resumo =
                resumoService.obterResumo(email);

        return ResponseEntity.ok(resumo);
    }
}
