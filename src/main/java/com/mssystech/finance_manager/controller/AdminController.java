package com.mssystech.finance_manager.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mssystech.finance_manager.dto.AlterarEstadoContaRequest;
import com.mssystech.finance_manager.dto.AlterarPerfilRequest;
import com.mssystech.finance_manager.dto.UsuarioAdminResponse;
import com.mssystech.finance_manager.service.AdminService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/usuarios")
    public ResponseEntity<List<UsuarioAdminResponse>> listarUsuarios() {
        return ResponseEntity.ok(adminService.listarUsuarios());
    }

    @GetMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioAdminResponse> buscarUsuario(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                adminService.buscarUsuario(id)
        );
    }

    @PatchMapping("/usuarios/{id}/perfil")
    public ResponseEntity<UsuarioAdminResponse> alterarPerfil(
            @PathVariable Long id,
            @RequestBody AlterarPerfilRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                adminService.alterarPerfil(
                        id,
                        request,
                        authentication.getName()
                )
        );
    }

    @PatchMapping("/usuarios/{id}/estado")
    public ResponseEntity<UsuarioAdminResponse> alterarEstado(
            @PathVariable Long id,
            @RequestBody AlterarEstadoContaRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                adminService.alterarEstado(
                        id,
                        request,
                        authentication.getName()
                )
        );
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> eliminarUsuario(
            @PathVariable Long id,
            Authentication authentication) {

        adminService.eliminarUsuario(
                id,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}
