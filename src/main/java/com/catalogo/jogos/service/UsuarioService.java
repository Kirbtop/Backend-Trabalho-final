package com.catalogo.jogos.service;

import com.catalogo.jogos.dto.UsuarioRequest;
import com.catalogo.jogos.dto.UsuarioResponse;
import com.catalogo.jogos.entity.Usuario;
import com.catalogo.jogos.exception.ConflictException;
import com.catalogo.jogos.exception.ResourceNotFoundException;
import com.catalogo.jogos.mapper.UsuarioMapper;
import com.catalogo.jogos.repository.UsuarioRepository;
import com.catalogo.jogos.util.OrdenacaoValidator;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioService {

    // Campos permitidos para ordenação (parâmetro sort)
    private static final Set<String> CAMPOS_ORDENACAO =
            Set.of("id", "nome", "email");

    private final UsuarioRepository repository;
    private final UsuarioMapper mapper;
    private final PasswordEncoder passwordEncoder;

    // Listar usuários com paginação
    @Transactional(readOnly = true)
    public Page<UsuarioResponse> getAll(Pageable pageable) {

        pageable = OrdenacaoValidator.sanitizar(
                pageable, CAMPOS_ORDENACAO, "id");

        return repository.findAll(pageable)
                .map(mapper::toResponse);
    }

    // Buscar usuário pelo ID
    @Transactional(readOnly = true)
    public UsuarioResponse getOne(Long id) {
        return mapper.toResponse(buscarPorId(id));
    }

    // Cadastrar usuário
    public UsuarioResponse create(UsuarioRequest request) {

        String email = request.email().trim()
                .toLowerCase(Locale.ROOT);

        if (repository.existsByEmail(email)) {
            throw new ConflictException("E-mail já cadastrado");
        }

        Usuario usuario = new Usuario();

        usuario.setNome(request.nome());
        usuario.setEmail(email);
        usuario.setSenha(
                passwordEncoder.encode(request.senha())
        );

        return mapper.toResponse(repository.save(usuario));
    }

    // Atualizar usuário
    public UsuarioResponse update(Long id, UsuarioRequest request) {

        Usuario usuario = buscarPorId(id);

        String email = request.email().trim()
                .toLowerCase(Locale.ROOT);

        if (!usuario.getEmail().equals(email)
                && repository.existsByEmail(email)) {

            throw new ConflictException("E-mail já cadastrado");
        }

        usuario.setNome(request.nome());
        usuario.setEmail(email);
        usuario.setSenha(
                passwordEncoder.encode(request.senha())
        );

        return mapper.toResponse(repository.save(usuario));
    }

    // Excluir usuário
    public void delete(Long id) {
        Usuario usuario = buscarPorId(id);
        repository.delete(usuario);
    }

    // Método auxiliar
    private Usuario buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuário não encontrado com ID " + id
                        )
                );
    }
}