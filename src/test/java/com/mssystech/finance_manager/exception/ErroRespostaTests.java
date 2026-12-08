package com.mssystech.finance_manager.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class ErroRespostaTests {

    @Test
    void deveCriarErroRespostaComTodosOsCampos() {

        LocalDateTime dataHora = LocalDateTime.of(
                2026, 12, 7, 10, 30, 0
        );

        ErroResposta resposta = new ErroResposta(
                400,
                "Bad Request",
                "Ocorreu um erro de validação.",
                dataHora
        );

        assertEquals(400, resposta.getStatus());
        assertEquals("Bad Request", resposta.getErro());
        assertEquals(
                "Ocorreu um erro de validação.",
                resposta.getMensagem()
        );
        assertEquals(dataHora, resposta.getDataHora());
        assertNotNull(resposta.getDataHora());
    }
}

