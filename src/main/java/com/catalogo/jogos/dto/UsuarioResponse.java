package com.catalogo.jogos.dto;

public record UsuarioResponse(
        Long id,
        String nome,
        String email
) {}