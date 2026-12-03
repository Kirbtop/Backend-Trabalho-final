package com.catalogo.jogos.config;

import com.catalogo.jogos.entity.Jogo;
import com.catalogo.jogos.repository.JogoRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Carrega jogos de exemplo na primeira execucao (so se a tabela estiver vazia)
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final JogoRepository jogoRepository;

    @Override
    public void run(String... args) {

        if (jogoRepository.count() > 0) {
            return;
        }

        jogoRepository.saveAll(List.of(
                jogo("Minecraft", "Sandbox",
                        "Jogo de mundo aberto com modos criativo e sobrevivencia."),
                jogo("Counter-Strike 2", "FPS",
                        "Jogo de tiro tatico em equipes."),
                jogo("The Witcher 3", "RPG",
                        "RPG de mundo aberto com historia profunda."),
                jogo("Terraria", "Sandbox",
                        "Jogo de aventura e exploracao."),
                jogo("Hollow Knight", "Metroidvania",
                        "Aventura de exploracao em um reino subterraneo."),
                jogo("Celeste", "Plataforma",
                        "Plataforma desafiador sobre escalar uma montanha.")
        ));
    }

    private Jogo jogo(String titulo, String genero, String descricao) {
        Jogo j = new Jogo();
        j.setTitulo(titulo);
        j.setGenero(genero);
        j.setDescricao(descricao);
        return j;
    }
}
