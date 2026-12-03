package com.catalogo.jogos.controller;

import com.catalogo.jogos.dto.UsuarioRequest;
import com.catalogo.jogos.dto.UsuarioResponse;
import com.catalogo.jogos.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService service;

    @Operation(summary = "Listar usuários")
    @GetMapping
    public ResponseEntity<Page<UsuarioResponse>> getAll(
            @ParameterObject
            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return ResponseEntity.ok(service.getAll(pageable));
    }

    @Operation(summary = "Buscar usuário pelo ID")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> getOne(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.getOne(id));
    }

    @Operation(summary = "Cadastrar usuário")
    @PostMapping
    public ResponseEntity<UsuarioResponse> create(
            @Valid @RequestBody UsuarioRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @Operation(summary = "Atualizar usuário")
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequest request,
            Authentication authentication) {

        verificarProprietario(id, authentication);

        return ResponseEntity.ok(service.update(id, request));
    }

    @Operation(summary = "Excluir usuário")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            Authentication authentication) {

        verificarProprietario(id, authentication);

        service.delete(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Verificar se o usuário é proprietário da conta")
    private void verificarProprietario(
            Long id,
            Authentication authentication) {

        UsuarioResponse usuario = service.getOne(id);

        if (!usuario.email().equals(authentication.getName())) {
            throw new AccessDeniedException(
                    "Você não possui permissão para alterar esta conta"
            );
        }
    }
}