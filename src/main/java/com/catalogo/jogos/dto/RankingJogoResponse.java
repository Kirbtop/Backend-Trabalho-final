package com.catalogo.jogos.dto;

public record RankingJogoResponse(
        Integer posicao,
        Long id,
        String titulo,
        String genero,
        Double mediaNota,
        Long totalAvaliacoes
) {}
