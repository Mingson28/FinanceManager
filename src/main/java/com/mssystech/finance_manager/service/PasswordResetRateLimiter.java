
package com.mssystech.finance_manager.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PasswordResetRateLimiter {

    private static final int LIMITE_PEDIDOS = 3;

    private static final Duration JANELA_TEMPO =
            Duration.ofMinutes(15);

    private final Map<String, ControlePedidos> pedidos =
            new ConcurrentHashMap<>();

    public boolean permitirPedido(String email) {

        String emailNormalizado = email
                .trim()
                .toLowerCase(Locale.ROOT);

        Instant agora = Instant.now();

        AtomicBoolean permitido = new AtomicBoolean(false);

        pedidos.compute(
                emailNormalizado,
                (chave, atual) -> {

                    if (atual == null
                            || Duration.between(
                                    atual.inicio(),
                                    agora
                            ).compareTo(JANELA_TEMPO) >= 0) {

                        permitido.set(true);

                        return new ControlePedidos(agora, 1);
                    }

                    if (atual.quantidade() >= LIMITE_PEDIDOS) {
                        permitido.set(false);
                        return atual;
                    }

                    permitido.set(true);

                    return new ControlePedidos(
                            atual.inicio(),
                            atual.quantidade() + 1
                    );
                }
        );

        return permitido.get();
    }

    @Scheduled(fixedRate = 900000)
    public void limparRegistosExpirados() {

        Instant agora = Instant.now();

        pedidos.entrySet().removeIf(
                entrada -> Duration.between(
                        entrada.getValue().inicio(),
                        agora
                ).compareTo(JANELA_TEMPO) >= 0
        );
    }

    private record ControlePedidos(
            Instant inicio,
            int quantidade
    ) {
    }
}
