
package com.catalogo.jogos.ratelimit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class RateLimitService {

    private final int maxRequests;
    private final long windowMillis;

    private final Map<String, RequestWindow> usuarios =
            new HashMap<>();

    public RateLimitService(
            @Value("${rate-limit.max-requests:3}") int maxRequests,
            @Value("${rate-limit.window-seconds:60}") long windowSeconds) {

        if (maxRequests <= 0 || windowSeconds <= 0) {
            throw new IllegalArgumentException(
                    "As configuracoes do Rate Limiting devem ser positivas."
            );
        }

        this.maxRequests = maxRequests;
        this.windowMillis = Math.multiplyExact(windowSeconds, 1000L);
    }

    public synchronized RateLimitResult verificarLimite(String usuario) {

        long agora = System.currentTimeMillis();

        // Remove os registros cujas janelas ja expiraram
        usuarios.entrySet().removeIf(entry ->
                agora - entry.getValue().inicio >= windowMillis
        );

        RequestWindow janela = usuarios.computeIfAbsent(
                usuario, chave -> new RequestWindow(agora)
        );

        // Verifica se o usuario atingiu o limite
        if (janela.quantidade >= maxRequests) {

            long tempoRestante =
                    windowMillis - (agora - janela.inicio);

            long retryAfter = Math.max(
                    1, (tempoRestante + 999) / 1000
            );

            return new RateLimitResult(false, retryAfter);
        }

        // Registra uma nova requisicao permitida
        janela.quantidade++;

        return new RateLimitResult(true, 0);
    }

    private static class RequestWindow {

        private final long inicio;
        private int quantidade;

        public RequestWindow(long inicio) {
            this.inicio = inicio;
            this.quantidade = 0;
        }
    }

    public record RateLimitResult(
            boolean permitido,
            long retryAfter
    ) {
    }
}
