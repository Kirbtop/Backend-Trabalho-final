package com.catalogo.jogos.dto;

import jakarta.validation.constraints.*;

public record InteracaoRequest(

        @NotNull(message = "O ID do jogo é obrigatório")
        @Positive
        Long jogoId,

        @NotNull(message = "A nota é obrigatória")
        @Min(value = 0, message = "A nota mínima é 0")
        @Max(value = 10, message = "A nota máxima é 10")
        Integer nota,

        @Size(max = 1000)
        String comentario

) {}
