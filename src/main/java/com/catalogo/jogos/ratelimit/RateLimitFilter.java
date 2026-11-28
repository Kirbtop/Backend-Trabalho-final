
package com.catalogo.jogos.ratelimit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;

    public RateLimitFilter(RateLimitService rateLimitService) {
        this.rateLimitService = rateLimitService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        return !("POST".equalsIgnoreCase(request.getMethod())
                && "/interacoes".equals(request.getServletPath()));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // Deixa o Spring Security tratar usuarios nao autenticados
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            filterChain.doFilter(request, response);
            return;
        }

        String usuario = authentication.getName();

        RateLimitService.RateLimitResult resultado =
                rateLimitService.verificarLimite(usuario);

        // Bloqueia requisicoes acima do limite
        if (!resultado.permitido()) {

            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());

            response.setHeader(
                    HttpHeaders.RETRY_AFTER,
                    String.valueOf(resultado.retryAfter())
            );

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write("""
                    {
                        "status": 429,
                        "erro": "Too Many Requests",
                        "mensagem": "Limite de requisicoes atingido. Tente novamente mais tarde.",
                        "retryAfter": %d
                    }
                    """.formatted(resultado.retryAfter()));

            return;
        }

        filterChain.doFilter(request, response);
    }
}
