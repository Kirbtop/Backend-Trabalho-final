package com.catalogo.jogos.dto;

public record MediaJogoResponse(
        Long jogoId,
        String titulo,
        Double mediaNota,
        Long totalAvaliacoes
) {}
