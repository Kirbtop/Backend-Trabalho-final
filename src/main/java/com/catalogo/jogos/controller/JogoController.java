package com.catalogo.jogos.controller;

import com.catalogo.jogos.dto.JogoRequest;
import com.catalogo.jogos.dto.JogoResponse;
import com.catalogo.jogos.dto.MediaJogoResponse;
import com.catalogo.jogos.dto.RankingJogoResponse;
import com.catalogo.jogos.service.JogoService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/jogos")
@RequiredArgsConstructor
public class JogoController {

    private final JogoService service;

    @Operation(summary = "Lista jogos com filtros (gênero, título e nota média)")
    @GetMapping
    public ResponseEntity<Page<JogoResponse>> getAll(
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) Double notaMin,
            @RequestParam(required = false) Double notaMax,
            @ParameterObject
            @PageableDefault(size = 10, sort = "titulo")
            Pageable pageable) {

        return ResponseEntity.ok(
                service.getAll(genero, titulo, notaMin, notaMax, pageable)
        );
    }

    @Operation(summary = "Ranking dos jogos mais bem avaliados")
    @GetMapping("/ranking")
    public ResponseEntity<List<RankingJogoResponse>> ranking(
            @RequestParam(defaultValue = "10") int limite,
            @RequestParam(defaultValue = "1") long minAvaliacoes) {

        return ResponseEntity.ok(
                service.ranking(limite, minAvaliacoes)
        );
    }

    @Operation(summary = "Busca um jogo pelo ID")
    @GetMapping("/{id}")
    public ResponseEntity<JogoResponse> getOne(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.getOne(id));
    }

    @Operation(summary = "Média de avaliações de um jogo")
    @GetMapping("/{id}/media")
    public ResponseEntity<MediaJogoResponse> media(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.calcularMedia(id));
    }

    @Operation(summary = "Adicionar um novo jogo")
    @PostMapping
    public ResponseEntity<JogoResponse> create(
            @Valid @RequestBody JogoRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @Operation(summary = "Atualizar um jogo existente")
    @PutMapping("/{id}")
    public ResponseEntity<JogoResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody JogoRequest request) {

        return ResponseEntity.ok(service.update(id, request));
    }

    @Operation(summary = "Deletar um jogo pelo ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        service.delete(id);

        return ResponseEntity.noContent().build();
    }
}