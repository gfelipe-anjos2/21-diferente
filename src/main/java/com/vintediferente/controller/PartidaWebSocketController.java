
package com.vintediferente.controller;

import java.util.Map;
import java.util.Objects;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import com.vintediferente.enums.StatusPartida;
import com.vintediferente.model.Jogador;
import com.vintediferente.model.Partida;
import com.vintediferente.service.PartidaNotificacaoService;
import com.vintediferente.service.PartidaService;
import com.vintediferente.service.PowerUpService;

@Controller
public class PartidaWebSocketController {

    private final PartidaService partidaService;
    private final PartidaNotificacaoService notificacaoService;
    private final PowerUpService powerUpService;

    public PartidaWebSocketController(
            PartidaService partidaService,
            PartidaNotificacaoService notificacaoService,
            PowerUpService powerUpService) {

        this.partidaService = partidaService;
        this.notificacaoService = notificacaoService;
        this.powerUpService = powerUpService;
    }

    @MessageMapping("/partidas/comprar")
    public void comprarCarta(
            @Payload AcaoPartida dados,
            SimpMessageHeaderAccessor headers) {

        Long contaId = obterContaIdDaSessao(headers);
        Partida partida = buscarPartida(dados.codigo());

        synchronized (partida) {
            validarPartidaEmAndamento(partida);

            Jogador jogador = identificarJogador(partida, contaId);

            boolean vezJogador1 =
                    partida.getRodadaAtual().isVezJogador1();

            if (partida.isJogador1(jogador) != vezJogador1) {
                throw new IllegalArgumentException(
                        "Não é sua vez de jogar."
                );
            }

            partida.comprarCarta();

            notificacaoService.enviarEstado(dados.codigo(), partida);
        }
    }

    @MessageMapping("/partidas/passar")
    public void passarVez(
            @Payload AcaoPartida dados,
            SimpMessageHeaderAccessor headers) {

        Long contaId = obterContaIdDaSessao(headers);
        Partida partida = buscarPartida(dados.codigo());

        synchronized (partida) {
            validarPartidaEmAndamento(partida);

            Jogador jogador = identificarJogador(partida, contaId);

            boolean vezJogador1 =
                    partida.getRodadaAtual().isVezJogador1();

            if (partida.isJogador1(jogador) != vezJogador1) {
                throw new IllegalArgumentException(
                        "Não é sua vez de jogar."
                );
            }

            partida.passarVez();

            if (partida.getRodadaAtual().ambosJogadoresPassaram()) {
                partida.encerrarRodada();
            }

            notificacaoService.enviarEstado(dados.codigo(), partida);
        }
    }

    @MessageMapping("/partidas/power-up")
    public void usarPowerUp(
            @Payload UsoPowerUp dados,
            SimpMessageHeaderAccessor headers) {

        Long contaId = obterContaIdDaSessao(headers);
        Partida partida = buscarPartida(dados.codigo());

        synchronized (partida) {
            validarPartidaEmAndamento(partida);

            Jogador jogador = identificarJogador(partida, contaId);

            boolean vezJogador1 =
                    partida.getRodadaAtual().isVezJogador1();

            if (partida.isJogador1(jogador) != vezJogador1) {
                throw new IllegalArgumentException(
                        "Não é sua vez de usar um Power-Up."
                );
            }

            powerUpService.usarPowerUp(
                    dados.powerUpId(),
                    partida,
                    jogador
            );

            partida.getRodadaAtual().registrarUsoPowerUp();

            notificacaoService.enviarEstado(dados.codigo(), partida);
        }
    }

    private Long obterContaIdDaSessao(
            SimpMessageHeaderAccessor headers) {

        Map<String, Object> atributos = headers.getSessionAttributes();

        if (atributos == null) {
            throw new IllegalArgumentException(
                    "Sessão não encontrada. Faça login novamente."
            );
        }

        Object valor = atributos.get("contaId");

        if (!(valor instanceof Long contaId)) {
            throw new IllegalArgumentException(
                    "Sessão inválida. Faça login novamente."
            );
        }

        return contaId;
    }

    private Partida buscarPartida(String codigo) {
        Partida partida = partidaService.buscarPartida(codigo);

        if (partida == null) {
            throw new IllegalArgumentException(
                    "Partida não encontrada."
            );
        }

        return partida;
    }

    private Jogador identificarJogador(
            Partida partida,
            Long contaId) {

        if (partida.getJogador1() != null
                && Objects.equals(
                        partida.getJogador1().getConta().getId(),
                        contaId)) {
            return partida.getJogador1();
        }

        if (partida.getJogador2() != null
                && Objects.equals(
                        partida.getJogador2().getConta().getId(),
                        contaId)) {
            return partida.getJogador2();
        }

        throw new IllegalArgumentException(
                "Você não participa desta partida."
        );
    }

    private void validarPartidaEmAndamento(Partida partida) {
        if (partida.getStatus() != StatusPartida.EM_ANDAMENTO) {
            throw new IllegalArgumentException(
                "A partida não está em andamento."
            );
        }

        if (partida.isAguardandoConfirmacaoResultado()) {
            throw new IllegalArgumentException(
                "Aguarde os dois jogadores confirmarem o resultado."
            );
        }
    }

    @MessageMapping("/partidas/resultado/confirmar")
    public void confirmarResultado(
            @Payload ConfirmacaoResultado dados,
            SimpMessageHeaderAccessor headers) {

        Long contaId = obterContaIdDaSessao(headers);
        Partida partida = buscarPartida(dados.codigo());

        synchronized (partida) {
            Jogador jogador = identificarJogador(partida, contaId);

            partida.registrarDecisaoResultado(
                jogador,
                dados.continuar()
            );

            notificacaoService.enviarEstado(dados.codigo(), partida);
        }
    }

    public record ConfirmacaoResultado(
        String codigo,
        boolean continuar
    ) {}

    public record AcaoPartida(String codigo) {}

    public record UsoPowerUp(String codigo, Long powerUpId) {}
}
