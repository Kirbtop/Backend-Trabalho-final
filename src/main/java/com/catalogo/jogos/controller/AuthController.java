package com.catalogo.jogos.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AuthController {

    // Rota protegida (HTTP Basic): se chegou aqui, o login deu certo
    @Operation(summary = "Confirmar login do usuário")
    @GetMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            Authentication authentication) {

        return ResponseEntity.ok(Map.of(
                "email", authentication.getName(),
                "mensagem", "Login realizado com sucesso"
        ));
    }
}
