
package com.vintediferente.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.vintediferente.enums.StatusPartida;
import com.vintediferente.model.Carta;
import com.vintediferente.model.Conta;
import com.vintediferente.model.Jogador;
import com.vintediferente.model.Partida;
import com.vintediferente.model.PowerUp;

@Service
public class PartidaService {

    private final CartaService cartaService;
    private final PowerUpService powerUpService;

    // Armazena as partidas ativas na memória do servidor.
    private final Map<String, Partida> partidas =
        new ConcurrentHashMap<>();

    public PartidaService(
        CartaService cartaService,
        PowerUpService powerUpService
    ) {
        this.cartaService = cartaService;
        this.powerUpService = powerUpService;
    }

    // Cria uma sala aguardando o segundo jogador.
    public String criarPartida(Conta contaJogador1) {

        if (contaJogador1 == null || contaJogador1.getId() == null) {
            throw new IllegalArgumentException(
                "É necessário informar uma conta cadastrada."
            );
        }

        List<Carta> cartas = cartaService.carregarCartas();
        List<PowerUp> powerUps = powerUpService.listarTodos();

        if (cartas.size() < 4) {
            throw new IllegalStateException(
                "São necessárias pelo menos quatro cartas cadastradas."
            );
        }

        if (powerUps.isEmpty()) {
            throw new IllegalStateException(
                "Não existem Power-Ups cadastrados."
            );
        }

        Jogador jogador1 = new Jogador(contaJogador1, 7);

        Partida partida = new Partida(jogador1, cartas);

        partida.setCatalogoPowerUps(powerUps);

        String codigo;

        do {
            codigo = UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
        } while (partidas.containsKey(codigo));

        partidas.put(codigo, partida);

        return codigo;
    }

    // Permite que o segundo jogador entre na sala.
    public Partida entrarPartida(
        String codigo,
        Conta contaJogador2
    ) {
        if (codigo == null || contaJogador2 == null
                || contaJogador2.getId() == null) {
            throw new IllegalArgumentException(
                "Código e conta do segundo jogador são obrigatórios."
            );
        }

        Partida partida = partidas.get(codigo.toUpperCase());

        if (partida == null) {
            throw new IllegalArgumentException(
                "Partida não encontrada."
            );
        }

        synchronized (partida) {

            if (partida.getStatus() != StatusPartida.AGUARDANDO_JOGADOR) {
                throw new IllegalStateException(
                    "Essa partida não está aguardando jogadores."
                );
            }

            if (partida.getJogador1().getConta().getId()
                    .equals(contaJogador2.getId())) {
                throw new IllegalArgumentException(
                    "Você não pode entrar na própria partida."
                );
            }

            Jogador jogador2 = new Jogador(contaJogador2, 7);

            partida.setJogador2(jogador2);
            partida.iniciarPartida();
        }

        return partida;
    }

    // Consulta uma partida pelo código.
    public Partida buscarPartida(String codigo) {

        if (codigo == null) {
            throw new IllegalArgumentException(
                "O código da partida é obrigatório."
            );
        }

        Partida partida = partidas.get(codigo.toUpperCase());

        if (partida == null) {
            throw new IllegalArgumentException(
                "Partida não encontrada."
            );
        }

        return partida;
    }
    public Map<String, Partida> listarPartidasDisponiveis() {
        Map<String, Partida> disponiveis = new ConcurrentHashMap<>();

        partidas.forEach((codigo, partida) -> {
            synchronized (partida) {
                if (partida.getStatus() == StatusPartida.AGUARDANDO_JOGADOR) {
                    disponiveis.put(codigo, partida);
                }
            }
        });

        return disponiveis;
    }
}
