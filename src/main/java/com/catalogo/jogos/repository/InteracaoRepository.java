package com.catalogo.jogos.repository;

import com.catalogo.jogos.entity.Interacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface InteracaoRepository extends JpaRepository<Interacao, Long> {

    Page<Interacao> findByUsuarioId(
            Long usuarioId, Pageable pageable);

    Page<Interacao> findByJogoId(
            Long jogoId, Pageable pageable);

    Page<Interacao> findByUsuarioIdAndJogoId(
            Long usuarioId, Long jogoId, Pageable pageable);

    // Média e quantidade de avaliações de um conjunto de jogos (1 consulta)
    @Query("""
            select i.jogo.id as jogoId,
                   avg(i.nota) as media,
                   count(i) as total
            from Interacao i
            where i.jogo.id in :ids
            group by i.jogo.id
            """)
    List<EstatisticaJogo> estatisticasPorJogos(
            @Param("ids") Collection<Long> ids);

    // Ranking: maior média primeiro; desempate por mais avaliações e título
    @Query("""
            select j.id as id,
                   j.titulo as titulo,
                   j.genero as genero,
                   avg(i.nota) as media,
                   count(i) as total
            from Interacao i
            join i.jogo j
            group by j.id, j.titulo, j.genero
            having count(i) >= :minAvaliacoes
            order by avg(i.nota) desc, count(i) desc, j.titulo asc
            """)
    List<ItemRanking> ranking(
            @Param("minAvaliacoes") long minAvaliacoes,
            Pageable pageable);

    interface EstatisticaJogo {
        Long getJogoId();
        Double getMedia();
        Long getTotal();
    }

    interface ItemRanking {
        Long getId();
        String getTitulo();
        String getGenero();
        Double getMedia();
        Long getTotal();
    }
}
