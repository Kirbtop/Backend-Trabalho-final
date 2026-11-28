package com.catalogo.jogos.mapper;

import com.catalogo.jogos.dto.InteracaoResponse;
import com.catalogo.jogos.entity.Interacao;
import org.springframework.stereotype.Component;

@Component
public class InteracaoMapper {

    public InteracaoResponse toResponse(Interacao interacao) {
        return new InteracaoResponse(
                interacao.getId(),
                interacao.getUsuario().getId(),
                interacao.getUsuario().getNome(),
                interacao.getJogo().getId(),
                interacao.getJogo().getTitulo(),
                interacao.getNota(),
                interacao.getComentario(),
                interacao.getDataCriacao()
        );
    }
}