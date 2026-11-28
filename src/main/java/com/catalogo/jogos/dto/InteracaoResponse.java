package com.catalogo.jogos.dto;

import java.time.LocalDateTime;

public record InteracaoResponse(
        Long id,
        Long usuarioId,
        String nomeUsuario,
        Long jogoId,
        String tituloJogo,
        Integer nota,
        String comentario,
        LocalDateTime dataCriacao
) {}