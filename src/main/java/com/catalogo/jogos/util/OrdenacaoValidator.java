package com.catalogo.jogos.util;

import com.catalogo.jogos.exception.BadRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

// Trata o parametro sort: ignora o valor de exemplo do Swagger ("string")
// e recusa com 400 campos que nao existem, em vez de dar erro 500.
public final class OrdenacaoValidator {

    private OrdenacaoValidator() {
    }

    public static Pageable sanitizar(
            Pageable pageable,
            Set<String> camposPermitidos,
            String ordenacaoPadrao) {

        List<Sort.Order> validas = new ArrayList<>();

        for (Sort.Order ordem : pageable.getSort()) {

            if (ehValorDeExemplo(ordem.getProperty())) {
                continue;
            }

            if (!camposPermitidos.contains(ordem.getProperty())) {
                throw new BadRequestException(
                        "Campo de ordenação inválido: "
                                + ordem.getProperty()
                                + ". Use: "
                                + String.join(
                                ", ",
                                new TreeSet<>(camposPermitidos)
                        )
                );
            }

            validas.add(ordem);
        }

        Sort sort = validas.isEmpty()
                ? Sort.by(ordenacaoPadrao)
                : Sort.by(validas);

        return PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                sort
        );
    }

    // Aceita: string, "string", ["string"] ou vazio
    private static boolean ehValorDeExemplo(String valor) {
        String limpo = valor
                .replace("[", "")
                .replace("]", "")
                .replace("\"", "")
                .trim();

        return limpo.isEmpty() || limpo.equalsIgnoreCase("string");
    }
}
