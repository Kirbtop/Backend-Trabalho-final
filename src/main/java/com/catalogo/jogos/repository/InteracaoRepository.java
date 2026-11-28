package com.catalogo.jogos.repository;

import com.catalogo.jogos.entity.Interacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InteracaoRepository extends JpaRepository<Interacao, Long> {

    Page<Interacao> findByUsuarioId(
            Long usuarioId, Pageable pageable);

    Page<Interacao> findByJogoId(
            Long jogoId, Pageable pageable);
}
