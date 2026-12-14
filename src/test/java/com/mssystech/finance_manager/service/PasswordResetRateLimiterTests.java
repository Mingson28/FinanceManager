
package com.mssystech.finance_manager.service;

import java.lang.reflect.Constructor;
import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class PasswordResetRateLimiterTests {

    private PasswordResetRateLimiter rateLimiter;

    @BeforeEach
    void configurar() {
        rateLimiter = new PasswordResetRateLimiter();
    }

    @Test
    void devePermitirTresPedidosDeRecuperacao() {

        assertTrue(rateLimiter.permitirPedido("teste@gmail.com"));
        assertTrue(rateLimiter.permitirPedido("teste@gmail.com"));
        assertTrue(rateLimiter.permitirPedido("teste@gmail.com"));
    }

    @Test
    void deveBloquearQuartoPedidoDeRecuperacao() {

        rateLimiter.permitirPedido("teste@gmail.com");
        rateLimiter.permitirPedido("teste@gmail.com");
        rateLimiter.permitirPedido("teste@gmail.com");

        assertFalse(rateLimiter.permitirPedido("teste@gmail.com"));
    }

    @Test
    void deveConsiderarEmailSemDiferencaDeMaiusculas() {

        assertTrue(rateLimiter.permitirPedido("Teste@gmail.com"));
        assertTrue(rateLimiter.permitirPedido("teste@gmail.com"));
        assertTrue(rateLimiter.permitirPedido("TESTE@gmail.com"));

        assertFalse(rateLimiter.permitirPedido("teste@gmail.com"));
    }

    @Test
    void deveTratarEspacosNoEmail() {

        assertTrue(rateLimiter.permitirPedido(" teste@gmail.com "));
        assertTrue(rateLimiter.permitirPedido("teste@gmail.com"));
        assertTrue(rateLimiter.permitirPedido(" TESTE@gmail.com "));

        assertFalse(rateLimiter.permitirPedido("teste@gmail.com"));
    }

    @Test
    void deveControlarEmailsDiferentesSeparadamente() {

        assertTrue(rateLimiter.permitirPedido("teste1@gmail.com"));
        assertTrue(rateLimiter.permitirPedido("teste1@gmail.com"));
        assertTrue(rateLimiter.permitirPedido("teste1@gmail.com"));

        assertFalse(rateLimiter.permitirPedido("teste1@gmail.com"));

        assertTrue(rateLimiter.permitirPedido("teste2@gmail.com"));
    }

    @Test
    void devePermitirNovosPedidosQuandoJanelaExpira() throws Exception {

        Map<String, Object> pedidos = obterPedidos();

        pedidos.put(
                "teste@gmail.com",
                criarControle(Instant.now().minusSeconds(901), 3)
        );

        assertTrue(rateLimiter.permitirPedido("teste@gmail.com"));
        assertTrue(rateLimiter.permitirPedido("teste@gmail.com"));
        assertTrue(rateLimiter.permitirPedido("teste@gmail.com"));

        assertFalse(rateLimiter.permitirPedido("teste@gmail.com"));
    }

    @Test
    void deveRemoverRegistosExpiradosSemRemoverRegistosValidos()
            throws Exception {

        Map<String, Object> pedidos = obterPedidos();

        pedidos.put(
                "expirado@gmail.com",
                criarControle(Instant.now().minusSeconds(901), 3)
        );

        pedidos.put(
                "valido@gmail.com",
                criarControle(Instant.now(), 1)
        );

        rateLimiter.limparRegistosExpirados();

        assertFalse(pedidos.containsKey("expirado@gmail.com"));
        assertTrue(pedidos.containsKey("valido@gmail.com"));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> obterPedidos() {

        return (Map<String, Object>) ReflectionTestUtils.getField(
                rateLimiter,
                "pedidos"
        );
    }

    private Object criarControle(Instant inicio, int quantidade)
            throws Exception {

        Class<?> classeControle = null;

        for (Class<?> classe : PasswordResetRateLimiter.class
                .getDeclaredClasses()) {

            if (classe.getSimpleName().equals("ControlePedidos")) {
                classeControle = classe;
                break;
            }
        }

        if (classeControle == null) {
            throw new IllegalStateException(
                    "Classe ControlePedidos não encontrada."
            );
        }

        Constructor<?> construtor = classeControle.getDeclaredConstructor(
                Instant.class,
                int.class
        );

        construtor.setAccessible(true);

        return construtor.newInstance(inicio, quantidade);
    }
}
