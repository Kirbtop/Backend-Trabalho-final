package com.catalogo.jogos.mapper;

import com.catalogo.jogos.dto.JogoResponse;
import com.catalogo.jogos.entity.Jogo;
import org.springframework.stereotype.Component;

@Component
public class JogoMapper {

    public JogoResponse toResponse(
            Jogo jogo,
            Double mediaNota,
            Long totalAvaliacoes) {

        return new JogoResponse(
                jogo.getId(),
                jogo.getTitulo(),
                jogo.getGenero(),
                jogo.getDescricao(),
                mediaNota,
                totalAvaliacoes
        );
    }
}
