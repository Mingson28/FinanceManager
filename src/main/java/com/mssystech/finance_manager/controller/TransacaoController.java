
package com.mssystech.finance_manager.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mssystech.finance_manager.model.Transacao;
import com.mssystech.finance_manager.service.TransacaoService;

@RestController
@RequestMapping("/api/transacoes")
public class TransacaoController {

    private final TransacaoService transacaoService;

    public TransacaoController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    // Listar ou filtrar transações do utilizador autenticado
    @GetMapping
    public ResponseEntity<List<Transacao>> listar(

            @RequestParam(required = false) String tipo,

            @RequestParam(required = false) String categoria,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataInicial,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataFinal,

            Authentication authentication) {

        String email = authentication.getName();

        List<Transacao> transacoes =
                transacaoService.filtrarPorUsuario(
                        email,
                        tipo,
                        categoria,
                        dataInicial,
                        dataFinal
                );

        return ResponseEntity.ok(transacoes);
    }

    // Consultar uma transação específica
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(
            @PathVariable Long id,
            Authentication authentication) {

        String email = authentication.getName();

        return transacaoService.buscarPorIdEUsuario(id, email)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                                "message",
                                "Transação não encontrada."
                        )));
    }

    // Registar uma nova transação
    @PostMapping
    public ResponseEntity<Transacao> criar(
            @RequestBody Transacao transacao,
            Authentication authentication) {

        String email = authentication.getName();

        Transacao novaTransacao =
                transacaoService.salvar(transacao, email);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(novaTransacao);
    }

    // Actualizar uma transação
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Long id,
            @RequestBody Transacao dados,
            Authentication authentication) {

        String email = authentication.getName();

        return transacaoService.atualizar(id, dados, email)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                                "message",
                                "Transação não encontrada."
                        )));
    }

    // Eliminar uma transação
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(
            @PathVariable Long id,
            Authentication authentication) {

        String email = authentication.getName();

        boolean eliminado =
                transacaoService.eliminar(id, email);

        if (!eliminado) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "message",
                            "Transação não encontrada."
                    ));
        }

        return ResponseEntity.noContent().build();
    }
}
