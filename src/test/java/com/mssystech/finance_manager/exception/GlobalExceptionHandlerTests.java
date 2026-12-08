package com.mssystech.finance_manager.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class GlobalExceptionHandlerTests {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler();

    @Test
    void deveTratarIllegalArgumentException() {

        IllegalArgumentException excecao =
                new IllegalArgumentException(
                        "A descrição é obrigatória."
                );

        ResponseEntity<ErroResposta> resposta =
                handler.tratarErroDeArgumento(excecao);

        assertEquals(
                HttpStatus.BAD_REQUEST,
                resposta.getStatusCode()
        );

        assertNotNull(resposta.getBody());

        assertEquals(
                400,
                resposta.getBody().getStatus()
        );

        assertEquals(
                "Bad Request",
                resposta.getBody().getErro()
        );

        assertEquals(
                "A descrição é obrigatória.",
                resposta.getBody().getMensagem()
        );

        assertNotNull(resposta.getBody().getDataHora());
    }

    @Test
    void devePreservarMensagemDaExcecao() {

        String mensagem = "O valor deve ser superior a zero.";

        ResponseEntity<ErroResposta> resposta =
                handler.tratarErroDeArgumento(
                        new IllegalArgumentException(mensagem)
                );

        assertNotNull(resposta.getBody());

        assertEquals(
                mensagem,
                resposta.getBody().getMensagem()
        );
    }
}

