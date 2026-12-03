package com.catalogo.jogos.service;

import com.catalogo.jogos.dto.InteracaoRequest;
import com.catalogo.jogos.dto.InteracaoResponse;
import com.catalogo.jogos.entity.Interacao;
import com.catalogo.jogos.entity.Jogo;
import com.catalogo.jogos.entity.Usuario;
import com.catalogo.jogos.exception.ResourceNotFoundException;
import com.catalogo.jogos.mapper.InteracaoMapper;
import com.catalogo.jogos.repository.InteracaoRepository;
import com.catalogo.jogos.repository.JogoRepository;
import com.catalogo.jogos.repository.UsuarioRepository;
import com.catalogo.jogos.util.OrdenacaoValidator;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class InteracaoService {

    // Campos permitidos para ordenação (parâmetro sort)
    private static final Set<String> CAMPOS_ORDENACAO =
            Set.of("id", "nota", "comentario", "dataCriacao");

    private final InteracaoRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final JogoRepository jogoRepository;
    private final InteracaoMapper mapper;

    // Listar avaliações com paginação e filtros
    @Transactional(readOnly = true)
    public Page<InteracaoResponse> getAll(
            Long usuarioId,
            Long jogoId,
            Pageable pageable) {

        pageable = OrdenacaoValidator.sanitizar(
                pageable, CAMPOS_ORDENACAO, "id");

        if (usuarioId != null && jogoId != null) {
            return repository
                    .findByUsuarioIdAndJogoId(usuarioId, jogoId, pageable)
                    .map(mapper::toResponse);
        }

        if (usuarioId != null) {
            return repository
                    .findByUsuarioId(usuarioId, pageable)
                    .map(mapper::toResponse);
        }

        if (jogoId != null) {
            return repository
                    .findByJogoId(jogoId, pageable)
                    .map(mapper::toResponse);
        }

        return repository.findAll(pageable)
                .map(mapper::toResponse);
    }

    // Buscar avaliação pelo ID
    @Transactional(readOnly = true)
    public InteracaoResponse getOne(Long id) {
        return mapper.toResponse(buscarPorId(id));
    }

    // Cadastrar avaliação
    public InteracaoResponse create(
            InteracaoRequest request,
            String emailAutenticado) {

        Usuario usuario = buscarUsuario(emailAutenticado);
        Jogo jogo = buscarJogo(request.jogoId());

        Interacao interacao = new Interacao();

        interacao.setUsuario(usuario);
        interacao.setJogo(jogo);
        interacao.setNota(request.nota());
        interacao.setComentario(request.comentario());

        return mapper.toResponse(repository.save(interacao));
    }

    // Atualizar avaliação
    public InteracaoResponse update(
            Long id,
            InteracaoRequest request,
            String emailAutenticado) {

        Interacao interacao = buscarPorId(id);

        verificarProprietario(interacao, emailAutenticado);

        Jogo jogo = buscarJogo(request.jogoId());

        interacao.setJogo(jogo);
        interacao.setNota(request.nota());
        interacao.setComentario(request.comentario());

        return mapper.toResponse(repository.save(interacao));
    }

    // Excluir avaliação
    public void delete(Long id, String emailAutenticado) {

        Interacao interacao = buscarPorId(id);

        verificarProprietario(interacao, emailAutenticado);

        repository.delete(interacao);
    }

    // Buscar avaliação
    private Interacao buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Avaliação não encontrada com ID " + id
                        )
                );
    }

    // Buscar usuário autenticado
    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuário não encontrado"
                        )
                );
    }

    // Buscar jogo
    private Jogo buscarJogo(Long id) {
        return jogoRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Jogo não encontrado com ID " + id
                        )
                );
    }

    // Verificar proprietário da avaliação
    private void verificarProprietario(
            Interacao interacao,
            String emailAutenticado) {

        if (!interacao.getUsuario().getEmail()
                .equals(emailAutenticado)) {

            throw new AccessDeniedException(
                    "Você não possui permissão para alterar esta avaliação"
            );
        }
    }
}