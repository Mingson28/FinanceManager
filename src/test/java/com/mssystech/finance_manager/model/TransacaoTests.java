package com.mssystech.finance_manager.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TransacaoTests {

    private Usuario usuario;
    private Transacao transacao;

    @BeforeEach
    void configurar() {
        usuario = new Usuario(
                "Mingson",
                "mingson.teste@gmail.com",
                "senha123"
        );

        transacao = new Transacao(
                "Salário",
                new BigDecimal("28000.00"),
                "RECEITA",
                "Salário",
                LocalDate.of(2026, 12, 2),
                usuario
        );
    }

    @Test
    void deveCriarTransacaoComConstrutorVazio() {
        Transacao novaTransacao = new Transacao();

        assertNotNull(novaTransacao);
        assertNull(novaTransacao.getId());
        assertNull(novaTransacao.getDescricao());
        assertNull(novaTransacao.getValor());
        assertNull(novaTransacao.getTipo());
        assertNull(novaTransacao.getCategoria());
        assertNull(novaTransacao.getData());
        assertNull(novaTransacao.getUsuario());
    }

    @Test
    void deveCriarTransacaoComTodosOsParametros() {
        assertEquals("Salário", transacao.getDescricao());
        assertEquals(new BigDecimal("28000.00"), transacao.getValor());
        assertEquals("RECEITA", transacao.getTipo());
        assertEquals("Salário", transacao.getCategoria());
        assertEquals(LocalDate.of(2026, 12, 2), transacao.getData());
        assertEquals(usuario, transacao.getUsuario());
    }

    @Test
    void deveRetornarIdInicialComoNulo() {
        assertNull(transacao.getId());
    }

    @Test
    void deveAlterarDescricao() {
        transacao.setDescricao("Venda de equipamento");

        assertEquals("Venda de equipamento", transacao.getDescricao());
    }

    @Test
    void deveAlterarValor() {
        transacao.setValor(new BigDecimal("1500.00"));

        assertEquals(new BigDecimal("1500.00"), transacao.getValor());
    }

    @Test
    void deveAlterarTipo() {
        transacao.setTipo("DESPESA");

        assertEquals("DESPESA", transacao.getTipo());
    }

    @Test
    void deveAlterarCategoria() {
        transacao.setCategoria("Educação");

        assertEquals("Educação", transacao.getCategoria());
    }

    @Test
    void deveAlterarData() {
        LocalDate novaData = LocalDate.of(2026, 12, 8);

        transacao.setData(novaData);

        assertEquals(novaData, transacao.getData());
    }

    @Test
    void deveAlterarUsuario() {
        Usuario novoUsuario = new Usuario(
                "Outro Utilizador",
                "outro.teste@gmail.com",
                "senha456"
        );

        transacao.setUsuario(novoUsuario);

        assertEquals(novoUsuario, transacao.getUsuario());
    }
}

