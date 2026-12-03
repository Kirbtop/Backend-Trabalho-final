
package com.catalogo.jogos.config;

import com.catalogo.jogos.ratelimit.RateLimitFilter;
import com.catalogo.jogos.ratelimit.RateLimitService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            RateLimitService rateLimitService) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // Necessario para o console do H2 abrir no navegador (usa frames)
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                )

                .authorizeHttpRequests(auth -> auth

                        // Pagina inicial (cadastro e login pelo navegador)
                        .requestMatchers(
                                HttpMethod.GET,
                                "/",
                                "/index.html"
                        ).permitAll()

                        // Console do H2 (tem login proprio)
                        .requestMatchers("/h2-console/**").permitAll()

                        // Documentacao Swagger / OpenAPI
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/usuarios"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/jogos",
                                "/jogos/**",
                                "/interacoes",
                                "/interacoes/**"
                        ).permitAll()

                        .anyRequest().authenticated()
                )

                .httpBasic(Customizer.withDefaults())

                // Executa o Rate Limiting depois da autenticacao
                .addFilterAfter(
                        new RateLimitFilter(rateLimitService),
                        BasicAuthenticationFilter.class
                );

        return http.build();
    }
}
