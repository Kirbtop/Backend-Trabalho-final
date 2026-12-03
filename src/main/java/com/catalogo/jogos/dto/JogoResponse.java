package com.catalogo.jogos.dto;

public record JogoResponse(
        Long id,
        String titulo,
        String genero,
        String descricao,
        Double mediaNota,
        Long totalAvaliacoes
) {}
