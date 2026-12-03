package com.catalogo.jogos.controller;

import com.catalogo.jogos.dto.InteracaoRequest;
import com.catalogo.jogos.dto.InteracaoResponse;
import com.catalogo.jogos.service.InteracaoService;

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
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/interacoes")
@RequiredArgsConstructor
public class InteracaoController {

    private final InteracaoService service;

    @Operation(summary = "Buscar interações com filtros (usuário e jogo)")
    @GetMapping
    public ResponseEntity<Page<InteracaoResponse>> getAll(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) Long jogoId,
            @ParameterObject
            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return ResponseEntity.ok(
                service.getAll(usuarioId, jogoId, pageable)
        );
    }

    @Operation(summary = "Buscar interação pelo ID")
    @GetMapping("/{id}")
    public ResponseEntity<InteracaoResponse> getOne(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.getOne(id));
    }

    @Operation(summary = "Cadastrar interação")
    @PostMapping
    public ResponseEntity<InteracaoResponse> create(
            @Valid @RequestBody InteracaoRequest request,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(
                        request,
                        authentication.getName()
                ));
    }

    @Operation(summary = "Atualizar interação")
    @PutMapping("/{id}")
    public ResponseEntity<InteracaoResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody InteracaoRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.update(
                        id,
                        request,
                        authentication.getName()
                )
        );
    }

    @Operation(summary = "Excluir interação")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            Authentication authentication) {

        service.delete(id, authentication.getName());

        return ResponseEntity.noContent().build();
    }
}