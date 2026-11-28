package com.catalogo.jogos.dto;

import jakarta.validation.constraints.*;

public record UsuarioRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100)
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 150)
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 6, max = 64,
                message = "A senha deve ter entre 6 e 64 caracteres")
        String senha

) {}