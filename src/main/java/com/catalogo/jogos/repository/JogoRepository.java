package com.catalogo.jogos.repository;

import com.catalogo.jogos.entity.Jogo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JogoRepository
        extends JpaRepository<Jogo, Long>,
        JpaSpecificationExecutor<Jogo> {

    Page<Jogo> findByGeneroIgnoreCase(
            String genero, Pageable pageable);

    Page<Jogo> findByTituloContainingIgnoreCase(
            String titulo, Pageable pageable);
}
