package com.catalogo.jogos.mapper;

import com.catalogo.jogos.dto.UsuarioResponse;
import com.catalogo.jogos.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail()
        );
    }
}