package com.catalogo.jogos.dto;

import jakarta.validation.constraints.*;

public record JogoRequest(

        @NotBlank(message = "O título é obrigatório")
        @Size(max = 150)
        String titulo,

        @NotBlank(message = "O gênero é obrigatório")
        @Size(max = 80)
        String genero,

        @Size(max = 2000)
        String descricao

) {}