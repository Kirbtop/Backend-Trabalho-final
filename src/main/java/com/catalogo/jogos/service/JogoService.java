package com.catalogo.jogos.service;

import com.catalogo.jogos.dto.JogoRequest;
import com.catalogo.jogos.dto.JogoResponse;
import com.catalogo.jogos.dto.MediaJogoResponse;
import com.catalogo.jogos.dto.RankingJogoResponse;
import com.catalogo.jogos.entity.Interacao;
import com.catalogo.jogos.entity.Jogo;
import com.catalogo.jogos.exception.BadRequestException;
import com.catalogo.jogos.exception.ResourceNotFoundException;
import com.catalogo.jogos.mapper.JogoMapper;
import com.catalogo.jogos.repository.InteracaoRepository;
import com.catalogo.jogos.repository.InteracaoRepository.EstatisticaJogo;
import com.catalogo.jogos.repository.InteracaoRepository.ItemRanking;
import com.catalogo.jogos.repository.JogoRepository;
import com.catalogo.jogos.util.OrdenacaoValidator;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Transactional
public class JogoService {

    private static final int LIMITE_MAXIMO_RANKING = 50;

    // Campos permitidos para ordenação (parâmetro sort)
    private static final Set<String> CAMPOS_ORDENACAO =
            Set.of("id", "titulo", "genero", "descricao");

    private final JogoRepository repository;
    private final InteracaoRepository interacaoRepository;
    private final JogoMapper mapper;

    // Listar jogos com paginação e filtros (gênero, título e nota média)
    @Transactional(readOnly = true)
    public Page<JogoResponse> getAll(
            String genero,
            String titulo,
            Double notaMin,
            Double notaMax,
            Pageable pageable) {

        pageable = OrdenacaoValidator.sanitizar(
                pageable, CAMPOS_ORDENACAO, "titulo");

        validarFiltroNota(notaMin, "notaMin");
        validarFiltroNota(notaMax, "notaMax");

        if (notaMin != null && notaMax != null && notaMin > notaMax) {
            throw new BadRequestException(
                    "notaMin não pode ser maior que notaMax"
            );
        }

        Page<Jogo> pagina = repository.findAll(
                montarFiltro(genero, titulo, notaMin, notaMax),
                pageable
        );

        Map<Long, EstatisticaJogo> estatisticas =
                buscarEstatisticas(pagina.getContent());

        return pagina.map(jogo -> montarResposta(jogo, estatisticas));
    }

    // Buscar jogo pelo ID
    @Transactional(readOnly = true)
    public JogoResponse getOne(Long id) {

        Jogo jogo = buscarPorId(id);

        return montarResposta(
                jogo,
                buscarEstatisticas(List.of(jogo))
        );
    }

    // Média de avaliações de um jogo
    @Transactional(readOnly = true)
    public MediaJogoResponse calcularMedia(Long id) {

        Jogo jogo = buscarPorId(id);

        EstatisticaJogo estatistica =
                buscarEstatisticas(List.of(jogo)).get(jogo.getId());

        return new MediaJogoResponse(
                jogo.getId(),
                jogo.getTitulo(),
                estatistica == null
                        ? null
                        : arredondar(estatistica.getMedia()),
                estatistica == null ? 0L : estatistica.getTotal()
        );
    }

    // Ranking dos jogos mais bem avaliados
    @Transactional(readOnly = true)
    public List<RankingJogoResponse> ranking(
            int limite,
            long minAvaliacoes) {

        if (limite < 1 || limite > LIMITE_MAXIMO_RANKING) {
            throw new BadRequestException(
                    "O limite deve estar entre 1 e "
                            + LIMITE_MAXIMO_RANKING
            );
        }

        if (minAvaliacoes < 1) {
            throw new BadRequestException(
                    "minAvaliacoes deve ser no mínimo 1"
            );
        }

        List<ItemRanking> itens = interacaoRepository.ranking(
                minAvaliacoes,
                PageRequest.of(0, limite)
        );

        return IntStream.range(0, itens.size())
                .mapToObj(i -> {
                    ItemRanking item = itens.get(i);

                    return new RankingJogoResponse(
                            i + 1,
                            item.getId(),
                            item.getTitulo(),
                            item.getGenero(),
                            arredondar(item.getMedia()),
                            item.getTotal()
                    );
                })
                .toList();
    }

    // Cadastrar jogo
    public JogoResponse create(JogoRequest request) {

        Jogo jogo = new Jogo();

        jogo.setTitulo(request.titulo());
        jogo.setGenero(request.genero());
        jogo.setDescricao(request.descricao());

        // Jogo novo ainda não possui avaliações
        return mapper.toResponse(repository.save(jogo), null, 0L);
    }

    // Atualizar jogo
    public JogoResponse update(Long id, JogoRequest request) {

        Jogo jogo = buscarPorId(id);

        jogo.setTitulo(request.titulo());
        jogo.setGenero(request.genero());
        jogo.setDescricao(request.descricao());

        Jogo salvo = repository.save(jogo);

        return montarResposta(
                salvo,
                buscarEstatisticas(List.of(salvo))
        );
    }

    // Excluir jogo
    public void delete(Long id) {
        Jogo jogo = buscarPorId(id);
        repository.delete(jogo);
    }

    // Método auxiliar
    private Jogo buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Jogo não encontrado com ID " + id
                        )
                );
    }

    // Filtros opcionais combináveis entre si
    private Specification<Jogo> montarFiltro(
            String genero,
            String titulo,
            Double notaMin,
            Double notaMax) {

        return (root, query, cb) -> {

            List<Predicate> predicados = new ArrayList<>();

            if (genero != null && !genero.isBlank()) {
                predicados.add(cb.equal(
                        cb.lower(root.<String>get("genero")),
                        genero.trim().toLowerCase()
                ));
            }

            if (titulo != null && !titulo.isBlank()) {
                predicados.add(cb.like(
                        cb.lower(root.<String>get("titulo")),
                        "%" + escaparLike(titulo.trim().toLowerCase()) + "%",
                        '\\'
                ));
            }

            // Jogos sem avaliações têm média nula e ficam fora do filtro
            if (notaMin != null) {
                predicados.add(cb.greaterThanOrEqualTo(
                        subqueryMedia(root, query, cb), notaMin
                ));
            }

            if (notaMax != null) {
                predicados.add(cb.lessThanOrEqualTo(
                        subqueryMedia(root, query, cb), notaMax
                ));
            }

            return cb.and(predicados.toArray(new Predicate[0]));
        };
    }

    // Subconsulta: média das notas do jogo
    private Subquery<Double> subqueryMedia(
            Root<Jogo> root,
            CriteriaQuery<?> query,
            CriteriaBuilder cb) {

        Subquery<Double> subquery = query.subquery(Double.class);
        Root<Interacao> interacao = subquery.from(Interacao.class);

        subquery.select(cb.avg(interacao.<Integer>get("nota")))
                .where(cb.equal(
                        interacao.get("jogo").get("id"),
                        root.get("id")
                ));

        return subquery;
    }

    // Busca média e total de avaliações de vários jogos de uma vez
    private Map<Long, EstatisticaJogo> buscarEstatisticas(
            Collection<Jogo> jogos) {

        Map<Long, EstatisticaJogo> mapa = new HashMap<>();

        if (jogos.isEmpty()) {
            return mapa;
        }

        List<Long> ids = jogos.stream().map(Jogo::getId).toList();

        interacaoRepository.estatisticasPorJogos(ids)
                .forEach(e -> mapa.put(e.getJogoId(), e));

        return mapa;
    }

    private JogoResponse montarResposta(
            Jogo jogo,
            Map<Long, EstatisticaJogo> estatisticas) {

        EstatisticaJogo estatistica = estatisticas.get(jogo.getId());

        return mapper.toResponse(
                jogo,
                estatistica == null
                        ? null
                        : arredondar(estatistica.getMedia()),
                estatistica == null ? 0L : estatistica.getTotal()
        );
    }

    private void validarFiltroNota(Double nota, String nome) {
        if (nota != null && (nota < 0 || nota > 10)) {
            throw new BadRequestException(
                    "O parâmetro " + nome + " deve estar entre 0 e 10"
            );
        }
    }

    // Duas casas decimais
    private Double arredondar(Double valor) {
        return valor == null
                ? null
                : Math.round(valor * 100.0) / 100.0;
    }

    private String escaparLike(String texto) {
        return texto
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
