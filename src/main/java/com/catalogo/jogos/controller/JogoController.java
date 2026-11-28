package com.catalogo.jogos.controller;

import com.catalogo.jogos.dto.JogoRequest;
import com.catalogo.jogos.dto.JogoResponse;
import com.catalogo.jogos.service.JogoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/jogos")
@RequiredArgsConstructor
public class JogoController {

    private final JogoService service;

    @GetMapping
    public ResponseEntity<Page<JogoResponse>> getAll(
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) String titulo,
            @PageableDefault(size = 10, sort = "titulo")
            Pageable pageable) {

        return ResponseEntity.ok(
                service.getAll(genero, titulo, pageable)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<JogoResponse> getOne(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.getOne(id));
    }

    @PostMapping
    public ResponseEntity<JogoResponse> create(
            @Valid @RequestBody JogoRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JogoResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody JogoRequest request) {

        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        service.delete(id);

        return ResponseEntity.noContent().build();
    }
}