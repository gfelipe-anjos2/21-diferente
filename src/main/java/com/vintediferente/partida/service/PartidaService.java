
package com.vintediferente.partida.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.vintediferente.carta.model.Carta;
import com.vintediferente.carta.service.CartaService;
import com.vintediferente.conta.model.Conta;
import com.vintediferente.enums.partida.StatusPartida;
import com.vintediferente.jogador.model.Jogador;
import com.vintediferente.partida.model.Partida;
import com.vintediferente.powerup.model.PowerUp;
import com.vintediferente.powerup.service.PowerUpService;

@Service
public class PartidaService {

    private final CartaService cartaService;
    private final PowerUpService powerUpService;

    private final Map<String, Partida> partidas =
        new ConcurrentHashMap<>();

    public PartidaService(
        CartaService cartaService,
        PowerUpService powerUpService
    ) {
        this.cartaService = cartaService;
        this.powerUpService = powerUpService;
    }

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

    public Partida entrarPartida(String codigo, Conta contaJogador2) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Código da sala inválido.");
        }

        if (contaJogador2 == null) {
            throw new IllegalArgumentException("É necessário estar logado.");
        }

        Partida partida = buscarPartida(codigo);

        synchronized (partida) {
            if (partida.getStatus() != StatusPartida.AGUARDANDO_JOGADOR) {
                throw new IllegalStateException(
                    "Esta sala não está mais disponível."
                );
            }

            if (partida.getJogador2() != null) {
                throw new IllegalStateException(
                    "Esta sala já possui dois jogadores."
                );
            }

            if (Objects.equals(
                    partida.getJogador1().getConta().getId(),
                    contaJogador2.getId())) {
                throw new IllegalArgumentException(
                    "Você não pode entrar na sua própria sala."
                );
            }

            Jogador jogador2 = new Jogador(contaJogador2, 7);
            partida.setJogador2(jogador2);
        }

        return partida;
    }

    public Partida iniciarPartida(
        String codigo,
        Conta contaSolicitante
    ) {
        if (contaSolicitante == null) {
            throw new IllegalArgumentException("É necessário estar logado.");
        }

        Partida partida = buscarPartida(codigo);

        synchronized (partida) {
            if (!Objects.equals(
                    partida.getJogador1().getConta().getId(),
                    contaSolicitante.getId())) {
                throw new IllegalStateException(
                    "Somente o criador da sala pode iniciar a partida."
                );
            }

            if (partida.getJogador2() == null) {
                throw new IllegalStateException(
                    "Aguarde o segundo jogador entrar."
                );
            }

            partida.iniciarPartida();
        }

        return partida;
    }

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

        Map<String, Partida> disponiveis =
            new ConcurrentHashMap<>();

        partidas.forEach((codigo, partida) -> {
            synchronized (partida) {
                if (partida.getStatus()
                        == StatusPartida.AGUARDANDO_JOGADOR) {
                    disponiveis.put(codigo, partida);
                }
            }
        });

        return disponiveis;
    }

    public String finalizarLobbyPorAbandono(Long contaId) {

        if (contaId == null) {
            return null;
        }

        for (Map.Entry<String, Partida> entrada : partidas.entrySet()) {

            String codigo = entrada.getKey();
            Partida partida = entrada.getValue();

            synchronized (partida) {

                if (partida.getStatus()
                        != StatusPartida.AGUARDANDO_JOGADOR) {
                    continue;
                }

                boolean ehLider = Objects.equals(
                    partida.getJogador1().getConta().getId(),
                    contaId
                );

                if (ehLider) {
                    partida.finalizarLobbyPorAbandono(
                        partida.getJogador1()
                    );

                    return codigo;
                }
            }
        }

        return null;
    }
    // Encerra por abandono depois que a tolerância termina.
    // Retorna o código da partida encerrada, ou null se não houver.
    public String finalizarPorAbandono(Long contaId) {

        if (contaId == null) {
            return null;
        }

        for (Map.Entry<String, Partida> entrada : partidas.entrySet()) {

            String codigo = entrada.getKey();
            Partida partida = entrada.getValue();

            synchronized (partida) {

                if (partida.getStatus() != StatusPartida.EM_ANDAMENTO) {
                    continue;
                }

                Jogador desconectado = null;

                if (Objects.equals(
                        partida.getJogador1().getConta().getId(),
                        contaId)) {
                    desconectado = partida.getJogador1();

                } else if (partida.getJogador2() != null
                        && Objects.equals(
                            partida.getJogador2().getConta().getId(),
                            contaId)) {
                    desconectado = partida.getJogador2();
                }

                if (desconectado != null) {
                    partida.finalizarPorAbandono(desconectado);
                    return codigo;
                }
            }
        }

        return null;
    }
}
