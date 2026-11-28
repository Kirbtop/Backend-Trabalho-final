package com.catalogo.jogos.service;

import com.catalogo.jogos.dto.JogoRequest;
import com.catalogo.jogos.dto.JogoResponse;
import com.catalogo.jogos.entity.Jogo;
import com.catalogo.jogos.exception.ResourceNotFoundException;
import com.catalogo.jogos.mapper.JogoMapper;
import com.catalogo.jogos.repository.JogoRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class JogoService {

    private final JogoRepository repository;
    private final JogoMapper mapper;

    // Listar jogos com paginação e filtros
    @Transactional(readOnly = true)
    public Page<JogoResponse> getAll(
            String genero,
            String titulo,
            Pageable pageable) {

        if (genero != null && !genero.isBlank()) {
            return repository
                    .findByGeneroIgnoreCase(genero, pageable)
                    .map(mapper::toResponse);
        }

        if (titulo != null && !titulo.isBlank()) {
            return repository
                    .findByTituloContainingIgnoreCase(titulo, pageable)
                    .map(mapper::toResponse);
        }

        return repository.findAll(pageable)
                .map(mapper::toResponse);
    }

    // Buscar jogo pelo ID
    @Transactional(readOnly = true)
    public JogoResponse getOne(Long id) {
        return mapper.toResponse(buscarPorId(id));
    }

    // Cadastrar jogo
    public JogoResponse create(JogoRequest request) {

        Jogo jogo = new Jogo();

        jogo.setTitulo(request.titulo());
        jogo.setGenero(request.genero());
        jogo.setDescricao(request.descricao());

        return mapper.toResponse(repository.save(jogo));
    }

    // Atualizar jogo
    public JogoResponse update(Long id, JogoRequest request) {

        Jogo jogo = buscarPorId(id);

        jogo.setTitulo(request.titulo());
        jogo.setGenero(request.genero());
        jogo.setDescricao(request.descricao());

        return mapper.toResponse(repository.save(jogo));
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
}